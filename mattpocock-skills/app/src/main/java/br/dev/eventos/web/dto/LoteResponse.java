package br.dev.eventos.web.dto;

import br.dev.eventos.domain.Lote;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoteResponse(
        Long id,
        Long eventId,
        String name,
        BigDecimal price,
        int totalQuantity,
        int availableQuantity,
        LocalDateTime saleStart,
        LocalDateTime saleEnd
) {

    public static LoteResponse from(Lote lote) {
        return new LoteResponse(
                lote.getId(),
                lote.getEvento().getId(),
                lote.getName(),
                lote.getPrice(),
                lote.getTotalQuantity(),
                lote.getAvailableQuantity(),
                lote.getSaleStart(),
                lote.getSaleEnd()
        );
    }
}
