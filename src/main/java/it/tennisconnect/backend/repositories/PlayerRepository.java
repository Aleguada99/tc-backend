package it.tennisconnect.backend.repositories;

import it.tennisconnect.backend.entities.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PlayerRepository extends JpaRepository<Player, UUID> {

    // ── QUERY RICHIESTA 2: Ordinamento base per naming convention ─────────────
    // Trova tutti i giocatori ordinati per ranking crescente (1 = numero 1).
    List<Player> findAllByOrderByRankingAsc();

    // Filtra per paese
    List<Player> findByCountryIgnoreCaseOrderByRankingAsc(String country);

    // Cerca per nome/cognome
    List<Player> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String firstName, String lastName);
}
