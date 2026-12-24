package org.agc.pong.api.dto;

import java.time.Instant;

public record HealthResponse(
        String status,
        String service,
        String podName,
        Instant timestamp
) {
}
