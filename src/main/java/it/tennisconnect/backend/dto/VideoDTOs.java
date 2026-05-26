package it.tennisconnect.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

public final class VideoDTOs {
    private VideoDTOs() {}

    public record VideoRequest(
            @NotBlank(message = "Titolo obbligatorio")
            @Size(min = 5, max = 255)
            String title,

            @NotBlank(message = "URL video obbligatorio")
            @Size(max = 500)
            String videoUrl,

            Integer durationSeconds
    ) {}

    public record VideoResponse(
            UUID id,
            String title,
            String videoUrl,
            Integer durationSeconds,
            LocalDateTime createdAt,
            String authorName
    ) {}
}
