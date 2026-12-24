package org.agc.pong.api.dto;

import java.time.Instant;

public record PongInfoResponse(
        String service,
        String podName,
        String appVersion,
        boolean requireToken,
        boolean secretTokenLoaded,
        String secretFilePath,
        boolean secretFileLoaded,
        Instant timestamp
) {
}
