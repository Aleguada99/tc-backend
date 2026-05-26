package it.tennisconnect.backend.dto;

import java.time.Instant;
import java.util.List;

public final class CommonDTOs {
    private CommonDTOs() {}

    /** Risposta di errore strutturata — stessa forma di Ridfix. */
    public record ApiError(
            Instant timestamp,
            int status,
            String error,
            String message,
            String path,
            List<FieldError> fieldErrors
    ) {}

    public record FieldError(
            String field,
            String message
    ) {}

    public record SimpleMessage(String message) {}
}
