package it.tennisconnect.backend.services;

import it.tennisconnect.backend.dto.TournamentDTOs;
import it.tennisconnect.backend.entities.Tournament;
import it.tennisconnect.backend.entities.enums.Surface;
import it.tennisconnect.backend.exceptions.ApiExceptions;
import it.tennisconnect.backend.mappers.MapperUtils;
import it.tennisconnect.backend.repositories.MatchRepository;
import it.tennisconnect.backend.repositories.TournamentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TournamentService {

    private final TournamentRepository tournaments;
    private final MatchRepository matches;

    public TournamentService(TournamentRepository tournaments, MatchRepository matches) {
        this.tournaments = tournaments;
        this.matches     = matches;
    }

    public List<TournamentDTOs.TournamentResponse> findAll() {
        return tournaments.findAll()
                .stream()
                .map(t -> MapperUtils.tournamentToResponse(t, matches.countByTournamentId(t.getId())))
                .toList();
    }

    public List<TournamentDTOs.TournamentResponse> findBySurface(Surface surface) {
        return tournaments.findBySurfaceOrderByNameAsc(surface)
                .stream()
                .map(t -> MapperUtils.tournamentToResponse(t, matches.countByTournamentId(t.getId())))
                .toList();
    }

    public TournamentDTOs.TournamentResponse findById(UUID id) {
        Tournament t = tournaments.findById(id)
                .orElseThrow(() -> new ApiExceptions.NotFound("Torneo non trovato: " + id));
        return MapperUtils.tournamentToResponse(t, matches.countByTournamentId(id));
    }

    @Transactional
    public TournamentDTOs.TournamentResponse create(TournamentDTOs.TournamentRequest req) {
        Tournament t = Tournament.builder()
                .name(req.name())
                .location(req.location())
                .surface(req.surface())
                .year(req.year())
                .build();
        tournaments.save(t);
        return MapperUtils.tournamentToResponse(t, 0L);
    }

    @Transactional
    public TournamentDTOs.TournamentResponse update(UUID id, TournamentDTOs.TournamentRequest req) {
        Tournament t = tournaments.findById(id)
                .orElseThrow(() -> new ApiExceptions.NotFound("Torneo non trovato: " + id));
        if (req.name()     != null) t.setName(req.name());
        if (req.location() != null) t.setLocation(req.location());
        if (req.surface()  != null) t.setSurface(req.surface());
        if (req.year()     != null) t.setYear(req.year());
        tournaments.save(t);
        return MapperUtils.tournamentToResponse(t, matches.countByTournamentId(id));
    }

    @Transactional
    public void delete(UUID id) {
        if (!tournaments.existsById(id))
            throw new ApiExceptions.NotFound("Torneo non trovato: " + id);
        tournaments.deleteById(id);
    }
}
