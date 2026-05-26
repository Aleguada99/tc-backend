package it.tennisconnect.backend.services;

import it.tennisconnect.backend.dto.CommentDTOs;
import it.tennisconnect.backend.entities.Comment;
import it.tennisconnect.backend.entities.User;
import it.tennisconnect.backend.entities.publication.Publication;
import it.tennisconnect.backend.exceptions.ApiExceptions;
import it.tennisconnect.backend.mappers.MapperUtils;
import it.tennisconnect.backend.repositories.CommentRepository;
import it.tennisconnect.backend.repositories.PublicationRepository;
import it.tennisconnect.backend.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CommentService {

    private final CommentRepository comments;
    private final PublicationRepository publications;

    public CommentService(CommentRepository comments, PublicationRepository publications) {
        this.comments     = comments;
        this.publications = publications;
    }

    /** Commenti di una pubblicazione specifica. */
    public List<CommentDTOs.CommentResponse> findByPublication(UUID publicationId) {
        return comments.findByPublicationIdOrderByCreatedAtDesc(publicationId)
                .stream()
                .map(MapperUtils::commentToResponse)
                .toList();
    }

    /** Conta i commenti di una pubblicazione (usa query JPQL aggregata). */
    public long countByPublication(UUID publicationId) {
        return comments.countByPublicationId(publicationId);
    }

    /** Crea un commento (richiede autenticazione ROLE_USER+). */
    @Transactional
    public CommentDTOs.CommentResponse create(CommentDTOs.CommentRequest req) {
        User user = SecurityUtils.currentUser();

        Publication pub = publications.findById(req.publicationId())
                .orElseThrow(() -> new ApiExceptions.NotFound("Pubblicazione non trovata: " + req.publicationId()));

        Comment comment = Comment.builder()
                .text(req.text())
                .user(user)
                .publication(pub)
                .build();

        comments.save(comment);
        return MapperUtils.commentToResponse(comment);
    }

    /** Elimina un commento (solo autore o ADMIN). */
    @Transactional
    public void delete(UUID id) {
        Comment comment = comments.findById(id)
                .orElseThrow(() -> new ApiExceptions.NotFound("Commento non trovato: " + id));

        User current = SecurityUtils.currentUser();
        if (!comment.getUser().getId().equals(current.getId())
                && !current.getRole().name().equals("ROLE_ADMIN")) {
            throw new ApiExceptions.Forbidden("Puoi eliminare solo i tuoi commenti");
        }

        comments.delete(comment);
    }
}
