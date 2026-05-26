package it.tennisconnect.backend.repositories;

import it.tennisconnect.backend.entities.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MatchRepository extends JpaRepository<Match, UUID> {

    // Tutti i match di un torneo
    List<Match> findByTournamentIdOrderByMatchDateDesc(UUID tournamentId);

    // Tutti i match di un giocatore (come player1 o player2)
    @Query("SELECT m FROM Match m WHERE m.player1.id = :playerId OR m.player2.id = :playerId ORDER BY m.matchDate DESC")
    List<Match> findAllByPlayerId(@Param("playerId") UUID playerId);

    // Conta i match di un torneo (aggregazione JPQL)
    @Query("SELECT COUNT(m) FROM Match m WHERE m.tournament.id = :tournamentId")
    long countByTournamentId(@Param("tournamentId") UUID tournamentId);
}
