package it.tennisconnect.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

public final class ArticleDTOs {
    private ArticleDTOs() {}

    public record ArticleRequest(
            @NotBlank(message = "Titolo obbligatorio")
            @Size(min = 5, max = 255, message = "Titolo: tra 5 e 255 caratteri")
            String title,

            @NotBlank(message = "Contenuto obbligatorio")
            @Size(min = 20, message = "Contenuto: minimo 20 caratteri")
            String content,

            @Size(max = 20)
            String readTime,

            @Size(max = 60)
            String category
    ) {}

    public record ArticleResponse(
            UUID id,
            String title,
            String content,
            String readTime,
            String category,
            LocalDateTime createdAt,
            String authorName,
            long commentsCount
    ) {}
}
