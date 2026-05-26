package it.tennisconnect.backend.dto;

import it.tennisconnect.backend.entities.enums.Surface;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.UUID;

public final class TournamentDTOs {
    private TournamentDTOs() {}

    public record TournamentRequest(
            @NotBlank @Size(max = 150) String name,
            @NotBlank @Size(max = 150) String location,
            @NotNull Surface surface,
            Integer year
    ) {}

    public record TournamentResponse(
            UUID id,
            String name,
            String location,
            Surface surface,
            Integer year,
            long matchesCount
    ) {}
}
