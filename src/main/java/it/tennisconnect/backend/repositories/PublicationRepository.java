// ─────────────────────────────────────────────────────────────────────────────
// FILE: repositories/PublicationRepository.java
// ─────────────────────────────────────────────────────────────────────────────
package it.tennisconnect.backend.repositories;

import it.tennisconnect.backend.entities.publication.Publication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PublicationRepository extends JpaRepository<Publication, UUID> {}
