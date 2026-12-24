package org.agc.pong.api;

import org.agc.pong.api.dto.ApiErrorResponse;
import org.agc.pong.api.dto.HealthResponse;
import org.agc.pong.api.dto.PongInfoResponse;
import org.agc.pong.api.dto.PongResponse;
import org.agc.pong.config.PongProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Instant;

@RestController
@RequestMapping("/api")
public class PongController {

    private static final String TOKEN_HEADER = "X-Pong-Token";
    private static final int MAX_NOTE_PREVIEW_LENGTH = 64;

    private final PongProperties properties;

    public PongController(PongProperties properties) {
        this.properties = properties;
    }

    @GetMapping("/health")
    public HealthResponse health() {
        return new HealthResponse(
                "UP",
                "pong",
                resolvePodName(),
                Instant.now()
        );
    }

    @GetMapping("/info")
    public PongInfoResponse info() {
        PongProperties.Auth auth = properties.getAuth();
        boolean tokenLoaded = StringUtils.hasText(auth.getToken());
        boolean fileLoaded = isReadableFile(auth.getSecretFilePath());
        return new PongInfoResponse(
                "pong",
                resolvePodName(),
                properties.getAppVersion(),
                auth.isRequireToken(),
                tokenLoaded,
                auth.getSecretFilePath(),
                fileLoaded,
                Instant.now()
        );
    }

    @GetMapping("/pong")
    public ResponseEntity<?> pong(
            @RequestParam(name = "message", defaultValue = "") String message,
            @RequestHeader(name = TOKEN_HEADER, required = false) String requestToken
    ) {
        PongProperties.Auth auth = properties.getAuth();
        boolean tokenVerified = false;

        if (auth.isRequireToken()) {
            if (!StringUtils.hasText(auth.getToken())) {
                ApiErrorResponse error = new ApiErrorResponse(
                        "SECRET_NOT_CONFIGURED",
                        "pong 服务已开启 Token 校验，但未加载 Secret（PONG_API_TOKEN 为空）",
                        Instant.now()
                );
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
            }
            if (!tokensEqual(auth.getToken(), requestToken)) {
                ApiErrorResponse error = new ApiErrorResponse(
                        "UNAUTHORIZED",
                        "X-Pong-Token 校验失败，请检查 Secret 配置",
                        Instant.now()
                );
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }
            tokenVerified = true;
        } else if (StringUtils.hasText(auth.getToken()) && tokensEqual(auth.getToken(), requestToken)) {
            tokenVerified = true;
        }

        String secretNotePreview = readSecretNotePreview(auth.getSecretFilePath());
        boolean secretFileLoaded = secretNotePreview != null;

        PongResponse response = new PongResponse(
                "pong",
                message,
                resolvePodName(),
                properties.getAppVersion(),
                tokenVerified,
                secretFileLoaded,
                secretFileLoaded ? secretNotePreview : "not-mounted",
                Instant.now()
        );
        return ResponseEntity.ok(response);
    }

    private String resolvePodName() {
        String hostname = System.getenv("HOSTNAME");
        if (StringUtils.hasText(hostname)) {
            return hostname;
        }
        return "local-pong";
    }

    private boolean tokensEqual(String expected, String actual) {
        if (actual == null) {
            return false;
        }
        byte[] expectedBytes = expected.getBytes(StandardCharsets.UTF_8);
        byte[] actualBytes = actual.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expectedBytes, actualBytes);
    }

    private boolean isReadableFile(String filePath) {
        if (!StringUtils.hasText(filePath)) {
            return false;
        }
        Path path = Path.of(filePath);
        return Files.isRegularFile(path) && Files.isReadable(path);
    }

    private String readSecretNotePreview(String filePath) {
        if (!isReadableFile(filePath)) {
            return null;
        }
        try {
            String content = Files.readString(Path.of(filePath), StandardCharsets.UTF_8).trim();
            if (content.length() <= MAX_NOTE_PREVIEW_LENGTH) {
                return content;
            }
            return content.substring(0, MAX_NOTE_PREVIEW_LENGTH) + "...";
        } catch (IOException ex) {
            return null;
        }
    }
}
