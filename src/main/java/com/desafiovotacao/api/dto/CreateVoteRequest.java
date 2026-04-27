package com.desafiovotacao.api.dto;

import com.desafiovotacao.domain.VoteChoice;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateVoteRequest(
        @NotBlank(message = "Identificador do associado e obrigatorio")
        String associateId,

        @NotBlank(message = "CPF do associado e obrigatorio")
        String cpf,

        @NotNull(message = "Escolha do voto e obrigatoria")
        VoteChoice choice
) {
}
