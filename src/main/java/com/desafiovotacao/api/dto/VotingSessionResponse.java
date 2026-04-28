package com.desafiovotacao.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

public record VotingSessionResponse(
        Long id,
        Long agendaId,

        @Schema(description = "Data/hora calculada de inicio da sessao.", example = "2026-04-27T18:19:09.037427-03:00")
        OffsetDateTime startsAt,

        @Schema(description = "Data/hora calculada de encerramento da sessao.", example = "2026-04-27T18:24:09.037427-03:00")
        OffsetDateTime endsAt
) {
}
