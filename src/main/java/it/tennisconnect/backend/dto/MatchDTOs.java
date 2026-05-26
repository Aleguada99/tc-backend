package it.tennisconnect.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public final class MatchDTOs {
    private MatchDTOs() {}

    public record MatchRequest(
            @NotNull UUID tournamentId,
            @NotNull UUID player1Id,
            @NotNull UUID player2Id,
            @Size(max = 100) String score,
            LocalDate matchDate,
            @Size(max = 60) String round
    ) {}

    public record MatchResponse(
            UUID id,
            UUID tournamentId,
            String tournamentName,
            PlayerDTOs.PlayerResponse player1,
            PlayerDTOs.PlayerResponse player2,
            String score,
            LocalDate matchDate,
            String round
    ) {}
}
