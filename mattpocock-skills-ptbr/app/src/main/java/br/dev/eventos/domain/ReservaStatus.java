package br.dev.eventos.domain;

/**
 * Estados possíveis de uma reserva. Os estados {@code CONFIRMED},
 * {@code CANCELLED} e {@code EXPIRED} são terminais.
 */
public enum ReservaStatus {
    ACTIVE,
    CONFIRMED,
    CANCELLED,
    EXPIRED
}
