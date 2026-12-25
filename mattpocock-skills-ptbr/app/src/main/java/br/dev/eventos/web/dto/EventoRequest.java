package br.dev.eventos.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record EventoRequest(
        @NotBlank(message = "não deve estar vazio")
        @Size(max = 200, message = "deve ter no máximo 200 caracteres")
        String name,

        @Size(max = 2000, message = "deve ter no máximo 2000 caracteres")
        String description,

        @NotNull(message = "é obrigatório")
        LocalDateTime startsAt,

        @NotNull(message = "é obrigatório")
        LocalDateTime endsAt,

        @Size(max = 255, message = "deve ter no máximo 255 caracteres")
        String venue
) {
}
