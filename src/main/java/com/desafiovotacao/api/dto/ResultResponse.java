package com.desafiovotacao.api.dto;

public record ResultResponse(
        Long agendaId,
        long yesVotes,
        long noVotes,
        long totalVotes,
        VotingResult result
) {
}
