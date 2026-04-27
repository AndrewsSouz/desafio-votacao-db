package com.desafiovotacao.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateAgendaRequest(
        @NotBlank(message = "Titulo da pauta e obrigatorio")
        String title,
        String description
) {
}
