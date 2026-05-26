package it.tennisconnect.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

public final class CommentDTOs {
    private CommentDTOs() {}

    public record CommentRequest(
            @NotBlank(message = "Testo obbligatorio")
            @Size(min = 2, max = 1000, message = "Commento: tra 2 e 1000 caratteri")
            String text,

            @NotNull(message = "ID pubblicazione obbligatorio")
            UUID publicationId
    ) {}

    public record CommentResponse(
            UUID id,
            String text,
            LocalDateTime createdAt,
            String authorName,
            UUID publicationId
    ) {}
}
