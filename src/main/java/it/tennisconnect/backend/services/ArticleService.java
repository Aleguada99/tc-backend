package it.tennisconnect.backend.services;

import it.tennisconnect.backend.dto.ArticleDTOs;
import it.tennisconnect.backend.entities.User;
import it.tennisconnect.backend.entities.publication.Article;
import it.tennisconnect.backend.exceptions.ApiExceptions;
import it.tennisconnect.backend.mappers.MapperUtils;
import it.tennisconnect.backend.repositories.ArticleRepository;
import it.tennisconnect.backend.repositories.CommentRepository;
import it.tennisconnect.backend.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ArticleService {

    private final ArticleRepository articles;
    private final CommentRepository comments;

    public ArticleService(ArticleRepository articles, CommentRepository comments) {
        this.articles = articles;
        this.comments = comments;
    }

    /** Tutti gli articoli, ordinati per data decrescente. */
    @Transactional(readOnly = true)
    public List<ArticleDTOs.ArticleResponse> findAll() {
        return articles.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(a -> MapperUtils.articleToResponse(a, comments.countByPublicationId(a.getId())))
                .toList();
    }

    /** Ricerca articoli per titolo (usa la query richiesta dal prof). */
    @Transactional(readOnly = true)
    public List<ArticleDTOs.ArticleResponse> search(String q) {
        return articles.findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(q)
                .stream()
                .map(a -> MapperUtils.articleToResponse(a, comments.countByPublicationId(a.getId())))
                .toList();
    }

    /** Filtra per categoria. */
    @Transactional(readOnly = true)
    public List<ArticleDTOs.ArticleResponse> findByCategory(String category) {
        return articles.findByCategoryOrderByCreatedAtDesc(category)
                .stream()
                .map(a -> MapperUtils.articleToResponse(a, comments.countByPublicationId(a.getId())))
                .toList();
    }

    /** Dettaglio singolo articolo. */
    @Transactional(readOnly = true)
    public ArticleDTOs.ArticleResponse findById(UUID id) {
        Article a = articles.findById(id)
                .orElseThrow(() -> new ApiExceptions.NotFound("Articolo non trovato: " + id));
        return MapperUtils.articleToResponse(a, comments.countByPublicationId(id));
    }

    /** Crea un nuovo articolo (ROLE_EDITOR o ROLE_ADMIN). */
    @Transactional
    public ArticleDTOs.ArticleResponse create(ArticleDTOs.ArticleRequest req) {
        User author = SecurityUtils.currentUser();
        Article article = new Article();
        article.setTitle(req.title());
        article.setContent(req.content());
        article.setReadTime(req.readTime());
        article.setCategory(req.category());
        article.setAuthor(author);
        articles.save(article);
        return MapperUtils.articleToResponse(article, 0L);
    }

    /** Aggiorna un articolo esistente (solo autore o ADMIN). */
    @Transactional
    public ArticleDTOs.ArticleResponse update(UUID id, ArticleDTOs.ArticleRequest req) {
        Article article = articles.findById(id)
                .orElseThrow(() -> new ApiExceptions.NotFound("Articolo non trovato: " + id));

        User current = SecurityUtils.currentUser();
        if (!article.getAuthor().getId().equals(current.getId())
                && !current.getRole().name().equals("ROLE_ADMIN")) {
            throw new ApiExceptions.Forbidden("Puoi modificare solo i tuoi articoli");
        }

        if (req.title()    != null) article.setTitle(req.title());
        if (req.content()  != null) article.setContent(req.content());
        if (req.readTime() != null) article.setReadTime(req.readTime());
        if (req.category() != null) article.setCategory(req.category());

        articles.save(article);
        return MapperUtils.articleToResponse(article, comments.countByPublicationId(id));
    }

    /** Elimina un articolo (solo autore o ADMIN). */
    @Transactional
    public void delete(UUID id) {
        Article article = articles.findById(id)
                .orElseThrow(() -> new ApiExceptions.NotFound("Articolo non trovato: " + id));

        User current = SecurityUtils.currentUser();
        if (!article.getAuthor().getId().equals(current.getId())
                && !current.getRole().name().equals("ROLE_ADMIN")) {
            throw new ApiExceptions.Forbidden("Puoi eliminare solo i tuoi articoli");
        }

        // Elimina prima i commenti per evitare FK constraint violation
        comments.findByPublicationIdOrderByCreatedAtDesc(id)
                .forEach(comments::delete);

        articles.delete(article);
    }
}
