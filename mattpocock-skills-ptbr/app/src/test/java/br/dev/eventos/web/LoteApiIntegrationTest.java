package br.dev.eventos.web;

import br.dev.eventos.domain.Evento;
import br.dev.eventos.persistence.EventoRepository;
import br.dev.eventos.persistence.LoteRepository;
import br.dev.eventos.persistence.ReservaRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LoteApiIntegrationTest {

    private static final LocalDateTime EVENT_START = LocalDateTime.of(2026, 12, 10, 20, 0);
    private static final LocalDateTime EVENT_END = EVENT_START.plusHours(3);

    private static final String VALID_BATCH = """
            {
              "name": "Lote 1",
              "price": 150.00,
              "totalQuantity": 100,
              "saleStart": "2026-11-01T10:00:00",
              "saleEnd": "2026-12-09T23:59:00"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private LoteRepository loteRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    // Sem @Transactional na classe: cada requisicao atravessa as fronteiras reais de transacao da aplicacao.
    // O banco em memoria e limpo antes de cada teste para manter os testes independentes entre si.
    // Reservas saem primeiro por causa da FK para ticket_batches.
    @BeforeEach
    void limparBanco() {
        reservaRepository.deleteAll();
        loteRepository.deleteAll();
        eventoRepository.deleteAll();
    }

    @Test
    void createsBatchWith201AndLocation() throws Exception {
        Evento evento = persistedEvent("Spring Summit");

        MvcResult result = mockMvc.perform(post("/api/events/{eventId}/batches", evento.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BATCH))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(
                        "/api/events/" + evento.getId() + "/batches/\\d+")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.eventId").value(evento.getId().intValue()))
                .andExpect(jsonPath("$.name").value("Lote 1"))
                .andExpect(jsonPath("$.price").isNumber())
                .andExpect(jsonPath("$.totalQuantity").value(100))
                .andExpect(jsonPath("$.availableQuantity").value(100))
                .andExpect(jsonPath("$.saleStart").value("2026-11-01T10:00:00"))
                .andExpect(jsonPath("$.saleEnd").value("2026-12-09T23:59:00"))
                .andReturn();

        String json = result.getResponse().getContentAsString();
        Number batchId = JsonPath.read(json, "$.id");
        assertThat(result.getResponse().getHeader("Location"))
                .isEqualTo("/api/events/" + evento.getId() + "/batches/" + batchId.longValue());
        assertThat(new BigDecimal(JsonPath.read(json, "$.price").toString()))
                .isEqualByComparingTo("150.00");

        // O Location anunciado precisa apontar para um recurso que a API de fato serve.
        mockMvc.perform(get(result.getResponse().getHeader("Location")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(batchId.intValue()))
                .andExpect(jsonPath("$.eventId").value(evento.getId().intValue()))
                .andExpect(jsonPath("$.name").value("Lote 1"))
                .andExpect(jsonPath("$.availableQuantity").value(100));
    }

    @Test
    void listsBatchesOfEventInIdOrder() throws Exception {
        Evento evento = persistedEvent("Spring Summit");
        createBatch(evento, "Lote 1");
        createBatch(evento, "Lote 2");

        mockMvc.perform(get("/api/events/{eventId}/batches", evento.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Lote 1"))
                .andExpect(jsonPath("$[1].name").value("Lote 2"))
                .andExpect(jsonPath("$[0].availableQuantity").value(100))
                .andExpect(jsonPath("$[0].eventId").value(evento.getId().intValue()));
    }

    @Test
    void returnsEmptyListForEventWithoutBatches() throws Exception {
        Evento evento = persistedEvent("Spring Summit");

        mockMvc.perform(get("/api/events/{eventId}/batches", evento.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void returns404WhenListingBatchesOfUnknownEvent() throws Exception {
        mockMvc.perform(get("/api/events/{eventId}/batches", 999_999))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/resource-not-found"))
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Evento com id 999999 não encontrado"));
    }

    @Test
    void returns404WhenCreatingBatchForUnknownEvent() throws Exception {
        mockMvc.perform(post("/api/events/{eventId}/batches", 999_999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BATCH))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Evento com id 999999 não encontrado"));
    }

    @Test
    void returns400WithFieldErrorsForInvalidFields() throws Exception {
        Evento evento = persistedEvent("Spring Summit");
        String body = """
                {
                  "name": "   ",
                  "price": -1.00,
                  "totalQuantity": 0,
                  "saleStart": "2026-11-01T10:00:00",
                  "saleEnd": "2026-12-09T23:59:00"
                }
                """;

        mockMvc.perform(post("/api/events/{eventId}/batches", evento.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/validation-error"))
                .andExpect(jsonPath("$.title").value("Requisição inválida"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Um ou mais campos são inválidos."))
                .andExpect(jsonPath("$.errors[*].field", hasItem("name")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("price")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("totalQuantity")));
    }

    @Test
    void returns400WhenSaleWindowIsInvalid() throws Exception {
        Evento evento = persistedEvent("Spring Summit");
        String body = """
                {
                  "name": "Lote 1",
                  "price": 150.00,
                  "totalQuantity": 100,
                  "saleStart": "2026-12-09T23:59:00",
                  "saleEnd": "2026-12-09T23:59:00"
                }
                """;

        mockMvc.perform(post("/api/events/{eventId}/batches", evento.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/validation-error"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[*].field", hasItem("saleEnd")))
                .andExpect(jsonPath("$.errors[*].message", hasItem("deve ser posterior a saleStart")));
    }

    @Test
    void findsBatchByEventAndId() throws Exception {
        Evento evento = persistedEvent("Spring Summit");
        createBatch(evento, "Lote 1");
        long batchId = idOfFirstBatch(evento);

        mockMvc.perform(get("/api/events/{eventId}/batches/{batchId}", evento.getId(), batchId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) batchId))
                .andExpect(jsonPath("$.eventId").value(evento.getId().intValue()))
                .andExpect(jsonPath("$.name").value("Lote 1"))
                .andExpect(jsonPath("$.availableQuantity").value(100));
    }

    @Test
    void returns404WhenBatchDoesNotBelongToEvent() throws Exception {
        Evento evento = persistedEvent("Spring Summit");
        Evento outroEvento = persistedEvent("Outro evento");
        createBatch(evento, "Lote 1");
        long batchId = idOfFirstBatch(evento);

        mockMvc.perform(get("/api/events/{eventId}/batches/{batchId}", outroEvento.getId(), batchId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/resource-not-found"))
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Lote com id " + batchId + " não encontrado"));
    }

    @Test
    void returns404AsProblemDetailForUnknownRoute() throws Exception {
        mockMvc.perform(get("/api/rota-inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/resource-not-found"))
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void returns405AsProblemDetailForUnsupportedMethod() throws Exception {
        mockMvc.perform(put("/api/events/1/batches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BATCH))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/validation-error"))
                .andExpect(jsonPath("$.title").value("Método não permitido"))
                .andExpect(jsonPath("$.status").value(405));
    }

    private Evento persistedEvent(String name) {
        Evento evento = Evento.create(name, null, EVENT_START, EVENT_END, null);
        return eventoRepository.save(evento);
    }

    private long idOfFirstBatch(Evento evento) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/events/{eventId}/batches", evento.getId()))
                .andExpect(status().isOk())
                .andReturn();
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$[0].id");
        return id.longValue();
    }

    private void createBatch(Evento evento, String name) throws Exception {
        String body = """
                {
                  "name": "%s",
                  "price": 150.00,
                  "totalQuantity": 100,
                  "saleStart": "2026-11-01T10:00:00",
                  "saleEnd": "2026-12-09T23:59:00"
                }
                """.formatted(name);

        mockMvc.perform(post("/api/events/{eventId}/batches", evento.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }
}
