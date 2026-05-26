package it.tennisconnect.backend.repositories;

import it.tennisconnect.backend.entities.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CommentRepository extends JpaRepository<Comment, UUID> {

    // Recupera tutti i commenti di una pubblicazione
    List<Comment> findByPublicationIdOrderByCreatedAtDesc(UUID publicationId);

    // ── QUERY RICHIESTA 3: Aggregazione JPQL ──────────────────────────────────
    // Conta quanti commenti ha una specifica pubblicazione.
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.publication.id = :pubId")
    long countByPublicationId(@Param("pubId") UUID pubId);

    // Commenti scritti da un utente specifico
    List<Comment> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
