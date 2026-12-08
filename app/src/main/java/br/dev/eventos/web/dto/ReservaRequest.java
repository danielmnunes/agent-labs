package br.dev.eventos.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReservaRequest(
        @NotNull(message = "é obrigatório")
        @Positive(message = "deve ser maior que zero")
        Integer quantity
) {
}
