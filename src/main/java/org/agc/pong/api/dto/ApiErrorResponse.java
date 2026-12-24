package org.agc.pong.api.dto;

import java.time.Instant;

public record ApiErrorResponse(
        String errorCode,
        String message,
        Instant timestamp
) {
}
