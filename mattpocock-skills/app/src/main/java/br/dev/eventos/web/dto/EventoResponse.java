package br.dev.eventos.web.dto;

import br.dev.eventos.domain.Evento;

import java.time.LocalDateTime;

public record EventoResponse(
        Long id,
        String name,
        String description,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        String venue
) {

    public static EventoResponse from(Evento evento) {
        return new EventoResponse(
                evento.getId(),
                evento.getName(),
                evento.getDescription(),
                evento.getStartsAt(),
                evento.getEndsAt(),
                evento.getVenue()
        );
    }
}
