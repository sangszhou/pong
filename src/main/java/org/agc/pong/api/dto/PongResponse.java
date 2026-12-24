package org.agc.pong.api.dto;

import java.time.Instant;

public record PongResponse(
        String reply,
        String echoMessage,
        String podName,
        String appVersion,
        boolean secretTokenVerified,
        boolean secretFileLoaded,
        String secretNotePreview,
        Instant timestamp
) {
}
