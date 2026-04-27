package com.desafiovotacao.api.dto;

import com.desafiovotacao.domain.VoteChoice;
import java.time.OffsetDateTime;

public record VoteResponse(
        Long id,
        Long agendaId,
        String associateId,
        VoteChoice choice,
        OffsetDateTime createdAt
) {
}
