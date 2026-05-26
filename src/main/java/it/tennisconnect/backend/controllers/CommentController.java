package it.tennisconnect.backend.controllers;

import it.tennisconnect.backend.dto.CommentDTOs;
import it.tennisconnect.backend.services.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService comments;

    public CommentController(CommentService comments) {
        this.comments = comments;
    }

    /** GET /api/comments?publicationId={uuid} — pubblica */
    @GetMapping
    public List<CommentDTOs.CommentResponse> listByPublication(
            @RequestParam UUID publicationId) {
        return comments.findByPublication(publicationId);
    }

    /** GET /api/comments/count?publicationId={uuid} — conta commenti (JPQL aggregazione) */
    @GetMapping("/count")
    public long count(@RequestParam UUID publicationId) {
        return comments.countByPublication(publicationId);
    }

    /** POST /api/comments — richiede autenticazione (ROLE_USER+) */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentDTOs.CommentResponse create(@Valid @RequestBody CommentDTOs.CommentRequest req) {
        return comments.create(req);
    }

    /** DELETE /api/comments/{id} — solo autore o ADMIN */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        comments.delete(id);
    }
}
