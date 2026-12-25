package br.dev.eventos.web.dto;

import br.dev.eventos.domain.Reserva;

import java.time.LocalDateTime;

public record ReservaResponse(
        Long id,
        Long batchId,
        int quantity,
        String status,
        LocalDateTime createdAt,
        LocalDateTime expiresAt
) {

    public static ReservaResponse from(Reserva reserva) {
        return new ReservaResponse(
                reserva.getId(),
                reserva.getLote().getId(),
                reserva.getQuantity(),
                reserva.getStatus().name(),
                reserva.getCreatedAt(),
                reserva.getExpiresAt()
        );
    }
}
