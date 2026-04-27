package com.desafiovotacao.api.dto;

import com.desafiovotacao.domain.VoteChoice;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateVoteRequest(
        @NotBlank(message = "Identificador do associado e obrigatorio")
        String associateId,

        @NotNull(message = "Escolha do voto e obrigatoria")
        VoteChoice choice
) {
}
