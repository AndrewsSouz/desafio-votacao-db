package com.desafiovotacao.api.dto;

import jakarta.validation.constraints.Positive;

public record OpenSessionRequest(
        @Positive(message = "Duracao da sessao deve ser positiva")
        Integer durationMinutes
) {
}
