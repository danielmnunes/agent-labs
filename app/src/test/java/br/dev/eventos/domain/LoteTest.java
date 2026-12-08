package br.dev.eventos.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoteTest {

    private static final LocalDateTime EVENT_START = LocalDateTime.of(2026, 12, 10, 20, 0);
    private static final LocalDateTime EVENT_END = EVENT_START.plusHours(3);
    private static final LocalDateTime SALE_START = LocalDateTime.of(2026, 11, 1, 10, 0);
    private static final LocalDateTime SALE_END = LocalDateTime.of(2026, 12, 9, 23, 59);

    private static Evento evento() {
        return Evento.create("Spring Summit", null, EVENT_START, EVENT_END, null);
    }

    @Test
    void createsBatchWithAvailableQuantityEqualToTotal() {
        Lote lote = Lote.create(evento(), "  Lote 1  ", new BigDecimal("150.00"), 100, SALE_START, SALE_END);

        assertThat(lote.getName()).isEqualTo("Lote 1");
        assertThat(lote.getPrice()).isEqualByComparingTo("150.00");
        assertThat(lote.getTotalQuantity()).isEqualTo(100);
        assertThat(lote.getAvailableQuantity()).isEqualTo(100);
        assertThat(lote.getSaleStart()).isEqualTo(SALE_START);
        assertThat(lote.getSaleEnd()).isEqualTo(SALE_END);
    }

    @Test
    void acceptsZeroPrice() {
        Lote lote = Lote.create(evento(), "Lote gratuito", BigDecimal.ZERO, 10, SALE_START, SALE_END);

        assertThat(lote.getPrice()).isEqualByComparingTo("0");
    }

    @Test
    void rejectsBlankName() {
        assertInvalid(
                () -> Lote.create(evento(), "  ", new BigDecimal("10.00"), 10, SALE_START, SALE_END),
                "name"
        );
    }

    @Test
    void rejectsNegativePrice() {
        assertInvalid(
                () -> Lote.create(evento(), "Lote 1", new BigDecimal("-0.01"), 10, SALE_START, SALE_END),
                "price"
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsNonPositiveTotalQuantity(int totalQuantity) {
        assertInvalid(
                () -> Lote.create(evento(), "Lote 1", new BigDecimal("10.00"), totalQuantity, SALE_START, SALE_END),
                "totalQuantity"
        );
    }

    @Test
    void rejectsMissingSaleWindow() {
        assertThatThrownBy(() -> Lote.create(evento(), "Lote 1", new BigDecimal("10.00"), 10, null, null))
                .isInstanceOfSatisfying(DomainValidationException.class, exception ->
                        assertThat(exception.errors())
                                .extracting(ValidationError::field)
                                .containsExactlyInAnyOrder("saleStart", "saleEnd"));
    }

    @Test
    void rejectsSaleWindowWhereStartIsNotBeforeEnd() {
        assertInvalid(
                () -> Lote.create(evento(), "Lote 1", new BigDecimal("10.00"), 10, SALE_END, SALE_END),
                "saleEnd"
        );
        assertInvalid(
                () -> Lote.create(evento(), "Lote 1", new BigDecimal("10.00"), 10, SALE_END, SALE_START),
                "saleEnd"
        );
    }

    @Test
    void rejectsMissingEvent() {
        assertInvalid(
                () -> Lote.create(null, "Lote 1", new BigDecimal("10.00"), 10, SALE_START, SALE_END),
                "eventId"
        );
    }

    private static void assertInvalid(Runnable action, String expectedField) {
        assertThatThrownBy(action::run)
                .isInstanceOfSatisfying(DomainValidationException.class, exception ->
                        assertThat(exception.errors())
                                .extracting(ValidationError::field)
                                .containsExactly(expectedField));
    }
}
