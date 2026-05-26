package it.tennisconnect.backend.dto;

import jakarta.validation.constraints.*;

import java.util.UUID;

public final class PlayerDTOs {
    private PlayerDTOs() {}

    public record PlayerRequest(
            @NotBlank @Size(max = 80) String firstName,
            @NotBlank @Size(max = 80) String lastName,

            @NotNull
            @Min(value = 1, message = "Ranking deve essere >= 1")
            Integer ranking,

            @NotBlank @Size(max = 80) String country,

            @Size(max = 10) String flag,

            @Min(14) @Max(60) Integer age,

            @Size(max = 20) String height,

            @Size(max = 20) String dominantHand,

            @Min(0) Integer titles,
            @Min(0) Integer grandSlams
    ) {}

    public record PlayerResponse(
            UUID id,
            String firstName,
            String lastName,
            Integer ranking,
            String country,
            String flag,
            Integer age,
            String height,
            String dominantHand,
            Integer titles,
            Integer grandSlams,
            String imageUrl
    ) {}
}
