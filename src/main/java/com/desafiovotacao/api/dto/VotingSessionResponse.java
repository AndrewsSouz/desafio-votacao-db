package com.desafiovotacao.api.dto;

import java.time.OffsetDateTime;

public record VotingSessionResponse(
        Long id,
        Long agendaId,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt
) {
}
