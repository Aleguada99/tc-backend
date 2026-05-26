// ─────────────────────────────────────────────────────────────────────────────
// FILE: repositories/UserRepository.java
// ─────────────────────────────────────────────────────────────────────────────
package it.tennisconnect.backend.repositories;

import it.tennisconnect.backend.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // ── QUERY RICHIESTA 4: Native SQL ──────────────────────────────────────────
    // Trova gli utenti registrati negli ultimi 30 giorni.
    @Query(value = "SELECT * FROM users WHERE registration_date >= CURRENT_DATE - 30",
           nativeQuery = true)
    List<User> findRecentlyRegistered();
}
