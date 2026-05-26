package it.tennisconnect.backend.controllers;

import it.tennisconnect.backend.dto.MatchDTOs;
import it.tennisconnect.backend.services.MatchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matches;

    public MatchController(MatchService matches) {
        this.matches = matches;
    }

    /** GET /api/matches?tournamentId={uuid}&playerId={uuid} */
    @GetMapping
    public List<MatchDTOs.MatchResponse> list(
            @RequestParam(required = false) UUID tournamentId,
            @RequestParam(required = false) UUID playerId) {

        if (tournamentId != null) return matches.findByTournament(tournamentId);
        if (playerId     != null) return matches.findByPlayer(playerId);
        return matches.findAll();
    }

    @GetMapping("/{id}")
    public MatchDTOs.MatchResponse getById(@PathVariable UUID id) {
        return matches.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public MatchDTOs.MatchResponse create(@Valid @RequestBody MatchDTOs.MatchRequest req) {
        return matches.create(req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {
        matches.delete(id);
    }
}
