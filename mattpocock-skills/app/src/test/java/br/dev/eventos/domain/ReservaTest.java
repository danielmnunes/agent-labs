package br.dev.eventos.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReservaTest {

    private static final LocalDateTime EVENT_START = LocalDateTime.of(2026, 12, 10, 20, 0);
    private static final LocalDateTime EVENT_END = EVENT_START.plusHours(3);
    private static final LocalDateTime SALE_START = LocalDateTime.of(2026, 11, 1, 10, 0);
    private static final LocalDateTime SALE_END = LocalDateTime.of(2026, 12, 9, 23, 59);
    private static final LocalDateTime CRIADA_EM = LocalDateTime.of(2026, 12, 7, 10, 0);
    private static final LocalDateTime EXPIRA_EM = CRIADA_EM.plusMinutes(10);

    private static Lote lote() {
        Evento evento = Evento.create("Spring Summit", null, EVENT_START, EVENT_END, null);
        return Lote.create(evento, "Lote 1", new BigDecimal("150.00"), 100, SALE_START, SALE_END);
    }

    private static Reserva reservaAtiva() {
        return Reserva.criar(lote(), 2, CRIADA_EM, EXPIRA_EM);
    }

    @Test
    void criaReservaAtivaComQuantidadeEDatas() {
        Reserva reserva = reservaAtiva();

        assertThat(reserva.getLote()).isNotNull();
        assertThat(reserva.getQuantity()).isEqualTo(2);
        assertThat(reserva.getStatus()).isEqualTo(ReservaStatus.ACTIVE);
        assertThat(reserva.getCreatedAt()).isEqualTo(CRIADA_EM);
        assertThat(reserva.getExpiresAt()).isEqualTo(EXPIRA_EM);
    }

    @Test
    void rejeitaLoteAusente() {
        assertInvalid(() -> Reserva.criar(null, 2, CRIADA_EM, EXPIRA_EM), "batchId");
    }

    @Test
    void rejeitaQuantidadeAusente() {
        assertInvalid(() -> Reserva.criar(lote(), null, CRIADA_EM, EXPIRA_EM), "quantity");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejeitaQuantidadeNaoPositiva(int quantity) {
        assertInvalid(() -> Reserva.criar(lote(), quantity, CRIADA_EM, EXPIRA_EM), "quantity");
    }

    @Test
    void rejeitaDatasAusentes() {
        assertThatThrownBy(() -> Reserva.criar(lote(), 2, null, null))
                .isInstanceOfSatisfying(DomainValidationException.class, exception ->
                        assertThat(exception.errors())
                                .extracting(ValidationError::field)
                                .containsExactlyInAnyOrder("createdAt", "expiresAt"));
    }

    @Test
    void rejeitaExpiracaoQueNaoEhPosteriorACriacao() {
        assertInvalid(() -> Reserva.criar(lote(), 2, CRIADA_EM, CRIADA_EM), "expiresAt");
        assertInvalid(() -> Reserva.criar(lote(), 2, CRIADA_EM, CRIADA_EM.minusMinutes(1)), "expiresAt");
    }

    @Test
    void confirmaReservaAtiva() {
        Reserva reserva = reservaAtiva();

        reserva.confirmar();

        assertThat(reserva.getStatus()).isEqualTo(ReservaStatus.CONFIRMED);
    }

    @Test
    void naoConfirmaReservaJaConfirmada() {
        Reserva reserva = reservaAtiva();
        reserva.confirmar();

        assertThatThrownBy(reserva::confirmar).isInstanceOf(ReservationConflictException.class);
    }

    @Test
    void cancelaReservaAtiva() {
        Reserva reserva = reservaAtiva();

        reserva.cancelar();

        assertThat(reserva.getStatus()).isEqualTo(ReservaStatus.CANCELLED);
    }

    @Test
    void cancelarReservaJaCanceladaEhIdempotente() {
        Reserva reserva = reservaAtiva();
        reserva.cancelar();

        reserva.cancelar();

        assertThat(reserva.getStatus()).isEqualTo(ReservaStatus.CANCELLED);
    }

    @Test
    void naoCancelaReservaConfirmada() {
        Reserva reserva = reservaAtiva();
        reserva.confirmar();

        assertThatThrownBy(reserva::cancelar).isInstanceOf(ReservationConflictException.class);
        assertThat(reserva.getStatus()).isEqualTo(ReservaStatus.CONFIRMED);
    }

    @Test
    void naoCancelaReservaExpirada() {
        Reserva reserva = reservaAtiva();
        reserva.expirar();

        assertThatThrownBy(reserva::cancelar).isInstanceOf(ReservationConflictException.class);
        assertThat(reserva.getStatus()).isEqualTo(ReservaStatus.EXPIRED);
    }

    @Test
    void expiraReservaAtiva() {
        Reserva reserva = reservaAtiva();

        reserva.expirar();

        assertThat(reserva.getStatus()).isEqualTo(ReservaStatus.EXPIRED);
    }

    @Test
    void expirarReservaJaExpiradaEhIdempotente() {
        Reserva reserva = reservaAtiva();
        reserva.expirar();

        reserva.expirar();

        assertThat(reserva.getStatus()).isEqualTo(ReservaStatus.EXPIRED);
    }

    @Test
    void naoExpiraReservaCancelada() {
        Reserva reserva = reservaAtiva();
        reserva.cancelar();

        assertThatThrownBy(reserva::expirar).isInstanceOf(ReservationConflictException.class);
        assertThat(reserva.getStatus()).isEqualTo(ReservaStatus.CANCELLED);
    }

    @Test
    void naoExpiraReservaConfirmada() {
        Reserva reserva = reservaAtiva();
        reserva.confirmar();

        assertThatThrownBy(reserva::expirar).isInstanceOf(ReservationConflictException.class);
        assertThat(reserva.getStatus()).isEqualTo(ReservaStatus.CONFIRMED);
    }

    @Test
    void consideraVencidaQuandoExpiracaoJaPassouOuEhIgualAoAgora() {
        Reserva reserva = reservaAtiva();

        assertThat(reserva.estaExpirada(EXPIRA_EM.minusSeconds(1))).isFalse();
        assertThat(reserva.estaExpirada(EXPIRA_EM)).isTrue();
        assertThat(reserva.estaExpirada(EXPIRA_EM.plusSeconds(1))).isTrue();
    }

    @Test
    void reservaCanceladaNaoEhConsideradaVencida() {
        Reserva reserva = reservaAtiva();
        reserva.cancelar();

        assertThat(reserva.estaExpirada(EXPIRA_EM.plusDays(1))).isFalse();
    }

    private static void assertInvalid(Runnable action, String expectedField) {
        assertThatThrownBy(action::run)
                .isInstanceOfSatisfying(DomainValidationException.class, exception ->
                        assertThat(exception.errors())
                                .extracting(ValidationError::field)
                                .containsExactly(expectedField));
    }
}
