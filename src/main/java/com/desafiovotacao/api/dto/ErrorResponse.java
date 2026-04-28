package com.desafiovotacao.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

public record ErrorResponse(
        @Schema(description = "Data/hora em que o erro foi gerado pela API.", example = "2026-04-27T18:19:09.037427-03:00")
        OffsetDateTime timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
