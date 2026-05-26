package it.tennisconnect.backend.entities.publication;

import jakarta.persistence.*;
import lombok.*;

/**
 * Tabella 4: videos  (figlia di Publication – JOINED)
 * Analisi video, highlight di match, interviste video.
 */
@Entity
@Table(name = "videos")
@DiscriminatorValue("VIDEO")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class Video extends Publication {

    /** URL del video (YouTube, Vimeo, ecc.). */
    @Column(nullable = false, length = 500)
    private String videoUrl;

    /** Durata in secondi. */
    private Integer durationSeconds;
}
