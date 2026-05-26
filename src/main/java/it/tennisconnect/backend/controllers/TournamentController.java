package it.tennisconnect.backend.controllers;

import it.tennisconnect.backend.dto.TournamentDTOs;
import it.tennisconnect.backend.entities.enums.Surface;
import it.tennisconnect.backend.services.TournamentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tournaments")
public class TournamentController {

    private final TournamentService tournaments;

    public TournamentController(TournamentService tournaments) {
        this.tournaments = tournaments;
    }

    /** GET /api/tournaments?surface=CLAY|GRASS|HARD */
    @GetMapping
    public List<TournamentDTOs.TournamentResponse> list(
            @RequestParam(required = false) Surface surface) {
        if (surface != null) return tournaments.findBySurface(surface);
        return tournaments.findAll();
    }

    @GetMapping("/{id}")
    public TournamentDTOs.TournamentResponse getById(@PathVariable UUID id) {
        return tournaments.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public TournamentDTOs.TournamentResponse create(@Valid @RequestBody TournamentDTOs.TournamentRequest req) {
        return tournaments.create(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public TournamentDTOs.TournamentResponse update(@PathVariable UUID id,
                                                     @Valid @RequestBody TournamentDTOs.TournamentRequest req) {
        return tournaments.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {
        tournaments.delete(id);
    }
}
