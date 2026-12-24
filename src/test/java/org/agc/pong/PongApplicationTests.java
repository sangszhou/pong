package org.agc.pong;

import org.agc.pong.api.PongController;
import org.agc.pong.api.dto.ApiErrorResponse;
import org.agc.pong.api.dto.PongResponse;
import org.agc.pong.config.PongProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class PongApplicationTests {

    @TempDir
    Path tempDir;

    @Test
    void contextLoads() {
    }

    @Test
    void pongRejectsMissingTokenWhenRequired() {
        PongProperties properties = new PongProperties();
        properties.getAuth().setRequireToken(true);
        properties.getAuth().setToken("demo-secret-token");
        PongController controller = new PongController(properties);

        ResponseEntity<?> response = controller.pong("hello", "wrong-token");
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        ApiErrorResponse error = assertInstanceOf(ApiErrorResponse.class, response.getBody());
        assertEquals("UNAUTHORIZED", error.errorCode());
    }

    @Test
    void pongReturnsReplyAndReadsSecretFile() throws IOException {
        Path secretNote = tempDir.resolve("secret-note.txt");
        Files.writeString(secretNote, "ark-secret-mounted", StandardCharsets.UTF_8);

        PongProperties properties = new PongProperties();
        properties.setAppVersion("2.0.0");
        properties.getAuth().setRequireToken(true);
        properties.getAuth().setToken("demo-secret-token");
        properties.getAuth().setSecretFilePath(secretNote.toString());

        PongController controller = new PongController(properties);
        ResponseEntity<?> response = controller.pong("hello-ark", "demo-secret-token");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        PongResponse body = assertInstanceOf(PongResponse.class, response.getBody());
        assertEquals("pong", body.reply());
        assertEquals("hello-ark", body.echoMessage());
        assertEquals("2.0.0", body.appVersion());
        assertTrue(body.secretTokenVerified());
        assertTrue(body.secretFileLoaded());
        assertEquals("ark-secret-mounted", body.secretNotePreview());
    }

    @Test
    void pongReportsMissingSecretWhenRequireTokenAndTokenEmpty() {
        PongProperties properties = new PongProperties();
        properties.getAuth().setRequireToken(true);
        properties.getAuth().setToken("");
        PongController controller = new PongController(properties);

        ResponseEntity<?> response = controller.pong("hi", null);
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertFalse(controller.info().secretTokenLoaded());
    }
}
