package br.dev.eventos.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoteRequest(
        @NotBlank(message = "não deve estar vazio")
        @Size(max = 200, message = "deve ter no máximo 200 caracteres")
        String name,

        @NotNull(message = "é obrigatório")
        @DecimalMin(value = "0.0", message = "deve ser maior ou igual a zero")
        @Digits(integer = 10, fraction = 2, message = "deve ter no máximo 10 dígitos inteiros e 2 decimais")
        BigDecimal price,

        @NotNull(message = "é obrigatório")
        @Positive(message = "deve ser maior que zero")
        Integer totalQuantity,

        @NotNull(message = "é obrigatório")
        LocalDateTime saleStart,

        @NotNull(message = "é obrigatório")
        LocalDateTime saleEnd
) {
}
