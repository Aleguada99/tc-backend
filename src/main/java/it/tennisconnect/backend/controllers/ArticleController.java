package it.tennisconnect.backend.controllers;

import it.tennisconnect.backend.dto.ArticleDTOs;
import it.tennisconnect.backend.services.ArticleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articles;

    public ArticleController(ArticleService articles) {
        this.articles = articles;
    }

    /** GET /api/articles — lista pubblica, opzionale filtro ?q= e ?category= */
    @GetMapping
    public List<ArticleDTOs.ArticleResponse> list(
            @RequestParam(required = false, defaultValue = "") String q,
            @RequestParam(required = false) String category) {

        if (category != null && !category.isBlank())
            return articles.findByCategory(category);
        if (!q.isBlank())
            return articles.search(q);
        return articles.findAll();
    }

    /** GET /api/articles/{id} */
    @GetMapping("/{id}")
    public ArticleDTOs.ArticleResponse getById(@PathVariable UUID id) {
        return articles.findById(id);
    }

    /** POST /api/articles — EDITOR o ADMIN */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('EDITOR','ADMIN')")
    public ArticleDTOs.ArticleResponse create(@Valid @RequestBody ArticleDTOs.ArticleRequest req) {
        return articles.create(req);
    }

    /** PUT /api/articles/{id} — EDITOR o ADMIN */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('EDITOR','ADMIN')")
    public ArticleDTOs.ArticleResponse update(@PathVariable UUID id,
                                               @Valid @RequestBody ArticleDTOs.ArticleRequest req) {
        return articles.update(id, req);
    }

    /** DELETE /api/articles/{id} — EDITOR o ADMIN */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('EDITOR','ADMIN')")
    public void delete(@PathVariable UUID id) {
        articles.delete(id);
    }
}
