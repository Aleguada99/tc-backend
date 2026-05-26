package it.tennisconnect.backend.services;

import it.tennisconnect.backend.dto.MatchDTOs;
import it.tennisconnect.backend.entities.Match;
import it.tennisconnect.backend.entities.Player;
import it.tennisconnect.backend.entities.Tournament;
import it.tennisconnect.backend.exceptions.ApiExceptions;
import it.tennisconnect.backend.mappers.MapperUtils;
import it.tennisconnect.backend.repositories.MatchRepository;
import it.tennisconnect.backend.repositories.PlayerRepository;
import it.tennisconnect.backend.repositories.TournamentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MatchService {

    private final MatchRepository matches;
    private final TournamentRepository tournaments;
    private final PlayerRepository players;

    public MatchService(MatchRepository matches,
                        TournamentRepository tournaments,
                        PlayerRepository players) {
        this.matches     = matches;
        this.tournaments = tournaments;
        this.players     = players;
    }

    public List<MatchDTOs.MatchResponse> findAll() {
        return matches.findAll()
                .stream()
                .map(MapperUtils::matchToResponse)
                .toList();
    }

    public List<MatchDTOs.MatchResponse> findByTournament(UUID tournamentId) {
        return matches.findByTournamentIdOrderByMatchDateDesc(tournamentId)
                .stream()
                .map(MapperUtils::matchToResponse)
                .toList();
    }

    public List<MatchDTOs.MatchResponse> findByPlayer(UUID playerId) {
        return matches.findAllByPlayerId(playerId)
                .stream()
                .map(MapperUtils::matchToResponse)
                .toList();
    }

    public MatchDTOs.MatchResponse findById(UUID id) {
        return matches.findById(id)
                .map(MapperUtils::matchToResponse)
                .orElseThrow(() -> new ApiExceptions.NotFound("Match non trovato: " + id));
    }

    @Transactional
    public MatchDTOs.MatchResponse create(MatchDTOs.MatchRequest req) {
        Tournament tournament = tournaments.findById(req.tournamentId())
                .orElseThrow(() -> new ApiExceptions.NotFound("Torneo non trovato: " + req.tournamentId()));
        Player player1 = players.findById(req.player1Id())
                .orElseThrow(() -> new ApiExceptions.NotFound("Giocatore 1 non trovato: " + req.player1Id()));
        Player player2 = players.findById(req.player2Id())
                .orElseThrow(() -> new ApiExceptions.NotFound("Giocatore 2 non trovato: " + req.player2Id()));

        if (player1.getId().equals(player2.getId()))
            throw new ApiExceptions.BadRequest("I due giocatori devono essere diversi");

        Match match = Match.builder()
                .tournament(tournament)
                .player1(player1)
                .player2(player2)
                .score(req.score())
                .matchDate(req.matchDate())
                .round(req.round())
                .build();

        matches.save(match);
        return MapperUtils.matchToResponse(match);
    }

    @Transactional
    public void delete(UUID id) {
        if (!matches.existsById(id))
            throw new ApiExceptions.NotFound("Match non trovato: " + id);
        matches.deleteById(id);
    }
}
