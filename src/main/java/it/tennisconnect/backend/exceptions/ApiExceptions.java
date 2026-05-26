package it.tennisconnect.backend.exceptions;

import org.springframework.http.HttpStatus;

/**
 * Gerarchia di eccezioni business — stessa struttura di Ridfix.
 * Il GlobalExceptionHandler le trasforma in risposte JSON strutturate.
 */
public final class ApiExceptions {
    private ApiExceptions() {}

    // ── Base ──────────────────────────────────────────────────────────────────
    public static abstract class ApiException extends RuntimeException {
        private final HttpStatus status;
        public ApiException(HttpStatus status, String message) {
            super(message);
            this.status = status;
        }
        public HttpStatus getStatus() { return status; }
    }

    // ── 400 Bad Request ───────────────────────────────────────────────────────
    public static class BadRequest extends ApiException {
        public BadRequest(String message) { super(HttpStatus.BAD_REQUEST, message); }
    }

    // ── 401 Unauthorized ──────────────────────────────────────────────────────
    public static class Unauthorized extends ApiException {
        public Unauthorized(String message) { super(HttpStatus.UNAUTHORIZED, message); }
    }

    // ── 403 Forbidden ─────────────────────────────────────────────────────────
    public static class Forbidden extends ApiException {
        public Forbidden(String message) { super(HttpStatus.FORBIDDEN, message); }
    }

    // ── 404 Not Found ─────────────────────────────────────────────────────────
    public static class NotFound extends ApiException {
        public NotFound(String message) { super(HttpStatus.NOT_FOUND, message); }
    }

    // ── 409 Conflict ──────────────────────────────────────────────────────────
    public static class Conflict extends ApiException {
        public Conflict(String message) { super(HttpStatus.CONFLICT, message); }
    }

    // ── 502 External Service ──────────────────────────────────────────────────
    public static class ExternalService extends ApiException {
        public ExternalService(String message) { super(HttpStatus.BAD_GATEWAY, message); }
    }
}
