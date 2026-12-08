package br.dev.eventos.web;

import br.dev.eventos.domain.Evento;
import br.dev.eventos.domain.Lote;
import br.dev.eventos.domain.Reserva;
import br.dev.eventos.domain.ReservaStatus;
import br.dev.eventos.persistence.EventoRepository;
import br.dev.eventos.persistence.LoteRepository;
import br.dev.eventos.persistence.ReservaRepository;
import org.junit.jupiter.api.AfterEach;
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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Prova, com corrida real de 20 threads virtuais sobre 5 ingressos, que o
 * decremento condicional da disponibilidade impede overselling.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ReservaConcorrenciaTest {

    private static final int TENTATIVAS = 20;
    private static final int INGRESSOS = 5;
    private static final LocalDateTime EVENT_START = LocalDateTime.of(2026, 12, 10, 20, 0);
    private static final LocalDateTime EVENT_END = EVENT_START.plusHours(3);
    private static final LocalDateTime SALE_START = LocalDateTime.of(2026, 11, 1, 10, 0);
    private static final LocalDateTime SALE_END = LocalDateTime.of(2026, 12, 9, 23, 59);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private LoteRepository loteRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @BeforeEach
    void preparar() {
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
    void apenasCincoDasVinteTentativasSimultaneasConseguemReservar() throws Exception {
        Lote lote = persistedBatch(INGRESSOS);

        CountDownLatch prontas = new CountDownLatch(TENTATIVAS);
        CountDownLatch largada = new CountDownLatch(1);
        List<Future<Integer>> futuros = new ArrayList<>();

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < TENTATIVAS; i++) {
                futuros.add(executor.submit(() -> {
                    prontas.countDown();
                    if (!largada.await(30, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Largada não liberada a tempo");
                    }
                    MvcResult resultado = mockMvc.perform(
                                    post("/api/batches/{batchId}/reservations", lote.getId())
                                            .contentType(MediaType.APPLICATION_JSON)
                                            .content("{\"quantity\": 1}"))
                            .andReturn();
                    return resultado.getResponse().getStatus();
                }));
            }

            assertThat(prontas.await(30, TimeUnit.SECONDS)).isTrue();
            largada.countDown();

            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> futuro : futuros) {
                statuses.add(futuro.get(60, TimeUnit.SECONDS));
            }

            assertThat(statuses).filteredOn(status -> status == 201).hasSize(INGRESSOS);
            assertThat(statuses).filteredOn(status -> status == 409).hasSize(TENTATIVAS - INGRESSOS);
        }

        Lote atual = loteRepository.findById(lote.getId()).orElseThrow();
        assertThat(atual.getAvailableQuantity()).isZero();
        assertThat(atual.getAvailableQuantity()).isNotNegative();

        List<Reserva> ativas = reservaRepository.findAll().stream()
                .filter(reserva -> reserva.getStatus() == ReservaStatus.ACTIVE)
                .toList();
        assertThat(ativas).hasSize(INGRESSOS);
        assertThat(ativas.stream().mapToInt(Reserva::getQuantity).sum()).isEqualTo(INGRESSOS);
    }

    private Lote persistedBatch(int totalQuantity) {
        Evento evento = eventoRepository.save(
                Evento.create("Spring Summit", null, EVENT_START, EVENT_END, null));
        return loteRepository.save(
                Lote.create(evento, "Lote 1", new BigDecimal("150.00"), totalQuantity, SALE_START, SALE_END));
    }
}
