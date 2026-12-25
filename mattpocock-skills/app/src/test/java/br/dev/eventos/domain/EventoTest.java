package br.dev.eventos.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventoTest {

    private static final LocalDateTime STARTS_AT = LocalDateTime.of(2026, 12, 10, 20, 0);
    private static final LocalDateTime ENDS_AT = STARTS_AT.plusHours(3);

    @Test
    void createsEventAndNormalizesText() {
        Evento evento = Evento.create("  Spring Summit  ", "  Uma conferência  ", STARTS_AT, ENDS_AT, "  Centro de Convenções  ");

        assertThat(evento.getName()).isEqualTo("Spring Summit");
        assertThat(evento.getDescription()).isEqualTo("Uma conferência");
        assertThat(evento.getVenue()).isEqualTo("Centro de Convenções");
        assertThat(evento.getStartsAt()).isEqualTo(STARTS_AT);
        assertThat(evento.getEndsAt()).isEqualTo(ENDS_AT);
    }

    @Test
    void turnsBlankOptionalTextIntoNull() {
        Evento evento = Evento.create("Spring Summit", "   ", STARTS_AT, ENDS_AT, "   ");

        assertThat(evento.getDescription()).isNull();
        assertThat(evento.getVenue()).isNull();
    }

    @Test
    void rejectsBlankName() {
        assertThatThrownBy(() -> Evento.create("   ", null, STARTS_AT, ENDS_AT, null))
                .isInstanceOfSatisfying(DomainValidationException.class, exception ->
                        assertThat(exception.errors())
                                .extracting(ValidationError::field)
                                .containsExactly("name"));
    }

    @Test
    void rejectsMissingDates() {
        assertThatThrownBy(() -> Evento.create("Spring Summit", null, null, null, null))
                .isInstanceOfSatisfying(DomainValidationException.class, exception ->
                        assertThat(exception.errors())
                                .extracting(ValidationError::field)
                                .containsExactlyInAnyOrder("startsAt", "endsAt"));
    }

    @Test
    void rejectsPeriodWhenStartIsEqualToEnd() {
        assertThatThrownBy(() -> Evento.create("Spring Summit", null, STARTS_AT, STARTS_AT, null))
                .isInstanceOfSatisfying(DomainValidationException.class, exception ->
                        assertThat(exception.errors())
                                .extracting(ValidationError::field)
                                .containsExactly("endsAt"));
    }

    @Test
    void rejectsPeriodWhenStartIsAfterEnd() {
        assertThatThrownBy(() -> Evento.create("Spring Summit", null, ENDS_AT, STARTS_AT, null))
                .isInstanceOfSatisfying(DomainValidationException.class, exception ->
                        assertThat(exception.errors())
                                .extracting(ValidationError::field)
                                .containsExactly("endsAt"));
    }
}
