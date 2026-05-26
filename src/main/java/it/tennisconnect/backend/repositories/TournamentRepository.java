package it.tennisconnect.backend.repositories;

import it.tennisconnect.backend.entities.Tournament;
import it.tennisconnect.backend.entities.enums.Surface;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TournamentRepository extends JpaRepository<Tournament, UUID> {

    // Filtra per superficie
    List<Tournament> findBySurfaceOrderByNameAsc(Surface surface);

    // Filtra per anno
    List<Tournament> findByYearOrderByNameAsc(Integer year);
}
