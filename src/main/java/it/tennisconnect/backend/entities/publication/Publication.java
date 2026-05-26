package it.tennisconnect.backend.entities.publication;

import it.tennisconnect.backend.entities.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Tabella 2: publications  (entity base della gerarchia JOINED)
 *
 * Ereditarietà InheritanceType.JOINED:
 *   – Article (tabella 3): aggiunge content, readTime, category
 *   – Video   (tabella 4): aggiunge videoUrl, durationSeconds
 */
@Entity
@Table(name = "publications")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "pub_type", discriminatorType = DiscriminatorType.STRING)
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class Publication {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Autore: ogni pubblicazione appartiene a un utente. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @PrePersist
    void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
