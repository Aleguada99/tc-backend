package it.tennisconnect.backend.entities.publication;

import jakarta.persistence.*;
import lombok.*;

/**
 * Tabella 3: articles  (figlia di Publication – JOINED)
 * Mappa agli articoli del magazine del frontend React.
 */
@Entity
@Table(name = "articles")
@DiscriminatorValue("ARTICLE")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class Article extends Publication {

    /** Corpo dell'articolo (testo lungo). */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /** Tempo stimato di lettura, es. "5 min". */
    @Column(length = 20)
    private String readTime;

    /** Categoria: Analisi, Grand Slam, Tecnica, News, Intervista. */
    @Column(length = 60)
    private String category;
}
