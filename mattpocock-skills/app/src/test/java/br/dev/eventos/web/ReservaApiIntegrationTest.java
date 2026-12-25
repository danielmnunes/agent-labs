package br.dev.eventos.web;

import br.dev.eventos.domain.Evento;
import br.dev.eventos.domain.Lote;
import br.dev.eventos.domain.Reserva;
import br.dev.eventos.domain.ReservaStatus;
import br.dev.eventos.persistence.EventoRepository;
import br.dev.eventos.persistence.LoteRepository;
import br.dev.eventos.persistence.ReservaRepository;
import br.dev.eventos.service.ReservaService;
import br.dev.eventos.support.MutableClock;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(ReservaApiIntegrationTest.RelogioDeTeste.class)
class ReservaApiIntegrationTest {

    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 12, 7, 10, 0);
    private static final LocalDateTime EVENT_START = LocalDateTime.of(2026, 12, 10, 20, 0);
    private static final LocalDateTime EVENT_END = EVENT_START.plusHours(3);
    private static final LocalDateTime SALE_START = LocalDateTime.of(2026, 11, 1, 10, 0);
    private static final LocalDateTime SALE_END = LocalDateTime.of(2026, 12, 9, 23, 59);

    @TestConfiguration
    static class RelogioDeTeste {

        @Bean
        @Primary
        MutableClock mutableClock() {
            return new MutableClock(AGORA);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MutableClock relogio;

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private LoteRepository loteRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ReservaService reservaService;

    // Sem @Transactional na classe: cada requisicao atravessa as fronteiras reais de transacao.
    // O banco em memoria e compartilhado entre contextos de teste, por isso e limpo antes e
    // depois de cada teste, sempre com as reservas primeiro por causa da FK para ticket_batches.
    @BeforeEach
    void preparar() {
        relogio.resetTo(AGORA);
        limparBanco();
    }

    @AfterEach
    void limpar() {
        limparBanco();
    }

    private void limparBanco() {
        reservaRepository.deleteAll();
        loteRepository.deleteAll();
        eventoRepository.deleteAll();
    }

    @Test
    void criaReservaCom201LocationECorpoCompleto() throws Exception {
        Lote lote = persistedBatch(100);

        MvcResult result = mockMvc.perform(post("/api/batches/{batchId}/reservations", lote.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 2}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern("/api/reservations/\\d+")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.batchId").value(lote.getId().intValue()))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.createdAt").value("2026-12-07T10:00:00"))
                .andExpect(jsonPath("$.expiresAt").value("2026-12-07T10:10:00"))
                .andReturn();

        assertThat(result.getResponse().getHeader("Location"))
                .isEqualTo("/api/reservations/" + idOf(result));
    }

    @Test
    void decrementaDisponibilidadeDoLote() throws Exception {
        Lote lote = persistedBatch(10);

        reserve(lote.getId(), 3);

        assertThat(availableOf(lote)).isEqualTo(7);
    }

    @Test
    void retorna404QuandoLoteNaoExiste() throws Exception {
        mockMvc.perform(post("/api/batches/{batchId}/reservations", 999_999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 1}"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/resource-not-found"))
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Lote com id 999999 não encontrado"));
    }

    @Test
    void retorna409QuandoNaoHaDisponibilidadeSuficiente() throws Exception {
        Lote lote = persistedBatch(1);

        mockMvc.perform(post("/api/batches/{batchId}/reservations", lote.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 2}"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/reservation-conflict"))
                .andExpect(jsonPath("$.title").value("Conflito na reserva"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value(
                        "Não há ingressos disponíveis suficientes no lote " + lote.getId() + "."));

        assertThat(availableOf(lote)).isEqualTo(1);
        assertThat(reservaRepository.count()).isZero();
    }

    @Test
    void retorna400ComErroDeCampoQuandoQuantityEstaAusente() throws Exception {
        Lote lote = persistedBatch(10);

        mockMvc.perform(post("/api/batches/{batchId}/reservations", lote.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/validation-error"))
                .andExpect(jsonPath("$.title").value("Requisição inválida"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Um ou mais campos são inválidos."))
                .andExpect(jsonPath("$.errors[*].field", hasItem("quantity")))
                .andExpect(jsonPath("$.errors[*].message", hasItem("é obrigatório")));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void retorna400ComErroDeCampoQuandoQuantityNaoEhPositiva(int quantity) throws Exception {
        Lote lote = persistedBatch(10);

        mockMvc.perform(post("/api/batches/{batchId}/reservations", lote.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": " + quantity + "}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[*].field", hasItem("quantity")))
                .andExpect(jsonPath("$.errors[*].message", hasItem("deve ser maior que zero")));
    }

    @Test
    void retorna400QuandoQuantityNaoEhNumero() throws Exception {
        Lote lote = persistedBatch(10);

        mockMvc.perform(post("/api/batches/{batchId}/reservations", lote.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": \"dois\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].field").value("body"));
    }

    @Test
    void consultaReservaCriadaPeloLocation() throws Exception {
        Lote lote = persistedBatch(10);
        MvcResult criada = reserve(lote.getId(), 2);
        Long reservaId = idOf(criada);

        mockMvc.perform(get(criada.getResponse().getHeader("Location")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(reservaId.intValue()))
                .andExpect(jsonPath("$.batchId").value(lote.getId().intValue()))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.createdAt").value("2026-12-07T10:00:00"))
                .andExpect(jsonPath("$.expiresAt").value("2026-12-07T10:10:00"));
    }

    @Test
    void retorna404AoConsultarReservaDesconhecida() throws Exception {
        mockMvc.perform(get("/api/reservations/{id}", 999_999))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/resource-not-found"))
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Reserva com id 999999 não encontrada"));
    }

    @Test
    void retorna410AoConsultarReservaExpiradaEDevolveDisponibilidadeUmaVez() throws Exception {
        Lote lote = persistedBatch(10);
        Long reservaId = idOf(reserve(lote.getId(), 2));
        relogio.avancar(Duration.ofMinutes(11));

        mockMvc.perform(get("/api/reservations/{id}", reservaId))
                .andExpect(status().isGone())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/reservation-expired"))
                .andExpect(jsonPath("$.title").value("Reserva expirada"))
                .andExpect(jsonPath("$.status").value(410))
                .andExpect(jsonPath("$.detail").value("Reserva com id " + reservaId + " expirou."));

        assertThat(availableOf(lote)).isEqualTo(10);

        // A expiração preguiçosa é idempotente: o segundo acesso não devolve de novo.
        mockMvc.perform(get("/api/reservations/{id}", reservaId))
                .andExpect(status().isGone());
        assertThat(availableOf(lote)).isEqualTo(10);
    }

    @Test
    void cancelaReservaEDevolveDisponibilidade() throws Exception {
        Lote lote = persistedBatch(10);
        Long reservaId = idOf(reserve(lote.getId(), 3));
        assertThat(availableOf(lote)).isEqualTo(7);

        mockMvc.perform(delete("/api/reservations/{id}", reservaId))
                .andExpect(status().isNoContent());

        assertThat(availableOf(lote)).isEqualTo(10);
        mockMvc.perform(get("/api/reservations/{id}", reservaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void cancelamentoEhIdempotente() throws Exception {
        Lote lote = persistedBatch(10);
        Long reservaId = idOf(reserve(lote.getId(), 3));

        mockMvc.perform(delete("/api/reservations/{id}", reservaId))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/reservations/{id}", reservaId))
                .andExpect(status().isNoContent());

        assertThat(availableOf(lote)).isEqualTo(10);
    }

    @Test
    void retorna404AoCancelarReservaDesconhecida() throws Exception {
        mockMvc.perform(delete("/api/reservations/{id}", 999_999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/resource-not-found"))
                .andExpect(jsonPath("$.detail").value("Reserva com id 999999 não encontrada"));
    }

    @Test
    void retorna410AoCancelarReservaExpiradaEDevolveDisponibilidadeUmaVez() throws Exception {
        Lote lote = persistedBatch(10);
        Long reservaId = idOf(reserve(lote.getId(), 2));
        relogio.avancar(Duration.ofMinutes(11));

        mockMvc.perform(delete("/api/reservations/{id}", reservaId))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/reservation-expired"));

        assertThat(availableOf(lote)).isEqualTo(10);

        mockMvc.perform(delete("/api/reservations/{id}", reservaId))
                .andExpect(status().isGone());
        assertThat(availableOf(lote)).isEqualTo(10);
    }

    @Test
    void retorna409AoCancelarReservaConfirmada() throws Exception {
        Lote lote = persistedBatch(10);
        Long reservaId = idOf(reserve(lote.getId(), 2));
        jdbcTemplate.update("UPDATE reservations SET status = 'CONFIRMED' WHERE id = ?", reservaId);

        mockMvc.perform(delete("/api/reservations/{id}", reservaId))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/reservation-conflict"))
                .andExpect(jsonPath("$.title").value("Conflito na reserva"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value(
                        "Reserva com id " + reservaId + " já foi confirmada e não pode ser cancelada."));

        assertThat(availableOf(lote)).isEqualTo(8);
    }

    @Test
    void varreduraExpiraVencidasEDevolveDisponibilidadeUmaVez() throws Exception {
        Lote lote = persistedBatch(10);
        reserve(lote.getId(), 2);
        reserve(lote.getId(), 3);
        relogio.avancar(Duration.ofMinutes(11));

        assertThat(reservaService.expirarVencidas()).isEqualTo(2);

        assertThat(availableOf(lote)).isEqualTo(10);
        assertThat(availableOf(lote) + somaQuantidades(ReservaStatus.ACTIVE)).isEqualTo(10);

        assertThat(reservaService.expirarVencidas()).isZero();
        assertThat(availableOf(lote)).isEqualTo(10);
    }

    @Test
    void varreduraNaoTocaReservasCanceladasNemConfirmadas() throws Exception {
        Lote lote = persistedBatch(10);
        Long cancelada = idOf(reserve(lote.getId(), 2));
        Long confirmada = idOf(reserve(lote.getId(), 3));
        mockMvc.perform(delete("/api/reservations/{id}", cancelada))
                .andExpect(status().isNoContent());
        jdbcTemplate.update("UPDATE reservations SET status = 'CONFIRMED' WHERE id = ?", confirmada);
        relogio.avancar(Duration.ofMinutes(11));

        assertThat(reservaService.expirarVencidas()).isZero();

        assertThat(availableOf(lote)).isEqualTo(7);
    }

    @Test
    void consultaReservaCanceladaComExpiracaoNoPassadoRetorna200SemDevolverNovamente() throws Exception {
        Lote lote = persistedBatch(10);
        Long reservaId = idOf(reserve(lote.getId(), 2));
        mockMvc.perform(delete("/api/reservations/{id}", reservaId))
                .andExpect(status().isNoContent());
        assertThat(availableOf(lote)).isEqualTo(10);

        relogio.avancar(Duration.ofMinutes(11));

        mockMvc.perform(get("/api/reservations/{id}", reservaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(reservaId.intValue()))
                .andExpect(jsonPath("$.batchId").value(lote.getId().intValue()))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        assertThat(availableOf(lote)).isEqualTo(10);
    }

    @Test
    void consultaReservaConfirmadaRetorna200ComCorpoCompleto() throws Exception {
        Lote lote = persistedBatch(10);
        Long reservaId = idOf(reserve(lote.getId(), 2));
        jdbcTemplate.update("UPDATE reservations SET status = 'CONFIRMED' WHERE id = ?", reservaId);

        mockMvc.perform(get("/api/reservations/{id}", reservaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(reservaId.intValue()))
                .andExpect(jsonPath("$.batchId").value(lote.getId().intValue()))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.createdAt").value("2026-12-07T10:00:00"))
                .andExpect(jsonPath("$.expiresAt").value("2026-12-07T10:10:00"));
    }

    private Lote persistedBatch(int totalQuantity) {
        Evento evento = eventoRepository.save(
                Evento.create("Spring Summit", null, EVENT_START, EVENT_END, null));
        return loteRepository.save(
                Lote.create(evento, "Lote 1", new BigDecimal("150.00"), totalQuantity, SALE_START, SALE_END));
    }

    private MvcResult reserve(Long batchId, int quantity) throws Exception {
        return mockMvc.perform(post("/api/batches/{batchId}/reservations", batchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": " + quantity + "}"))
                .andExpect(status().isCreated())
                .andReturn();
    }

    private static Long idOf(MvcResult result) throws Exception {
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private int availableOf(Lote lote) {
        return loteRepository.findById(lote.getId()).orElseThrow().getAvailableQuantity();
    }

    private int somaQuantidades(ReservaStatus status) {
        return reservaRepository.findAll().stream()
                .filter(reserva -> reserva.getStatus() == status)
                .mapToInt(Reserva::getQuantity)
                .sum();
    }
}
