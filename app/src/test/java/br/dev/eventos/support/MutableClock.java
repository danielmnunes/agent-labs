package br.dev.eventos.support;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * Relógio controlável pelos testes: permite avançar o tempo sem sleeps.
 * O fuso padrão é UTC para que {@link LocalDateTime} seja previsível.
 */
public final class MutableClock extends Clock {

    private Instant instant;
    private final ZoneId zone;

    public MutableClock(LocalDateTime inicio) {
        this(inicio.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    }

    public MutableClock(Instant instant, ZoneId zone) {
        this.instant = instant;
        this.zone = zone;
    }

    public void avancar(Duration duracao) {
        instant = instant.plus(duracao);
    }

    public void resetTo(LocalDateTime momento) {
        instant = momento.toInstant(ZoneOffset.UTC);
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return new MutableClock(instant, zone);
    }

    @Override
    public Instant instant() {
        return instant;
    }
}
