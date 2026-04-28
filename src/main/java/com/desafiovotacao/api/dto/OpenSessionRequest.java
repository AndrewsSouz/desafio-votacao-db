package com.desafiovotacao.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

public record OpenSessionRequest(
        @Schema(
                description = "Duracao da sessao em minutos. Nao envie timestamp ou data neste campo.",
                example = "5",
                minimum = "1",
                maximum = "1440"
        )
        @Max(value = 1440, message = "Duracao da sessao deve ser no maximo 1440 minutos")
        @Positive(message = "Duracao da sessao deve ser positiva")
        Integer durationMinutes
) {
}
