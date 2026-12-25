package br.dev.eventos.domain;

public class ReservaExpiredException extends RuntimeException {

    public ReservaExpiredException(Long id) {
        super("Reserva com id " + id + " expirou.");
    }
}
