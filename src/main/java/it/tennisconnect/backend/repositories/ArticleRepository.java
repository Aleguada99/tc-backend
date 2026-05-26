package it.tennisconnect.backend.repositories;

import it.tennisconnect.backend.entities.publication.Article;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ArticleRepository extends JpaRepository<Article, UUID> {

    // ── QUERY RICHIESTA 1: Filtro + Ordinamento per naming convention ──────────
    // Trova articoli per titolo (case-insensitive) ordinati per data decrescente.
    List<Article> findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(String title);

    // Tutti gli articoli ordinati per data (usato da findAll nel service)
    List<Article> findAllByOrderByCreatedAtDesc();

    // Filtra per categoria
    List<Article> findByCategoryOrderByCreatedAtDesc(String category);
}
