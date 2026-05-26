package it.tennisconnect.backend.entities;

import it.tennisconnect.backend.entities.enums.Surface;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * Tabella 7: tournaments
 * Tornei ATP (es. Wimbledon, Roland Garros, US Open).
 */
@Entity
@Table(name = "tournaments")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tournament {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 150)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Surface surface;

    /** Anno di edizione, es. 2026. */
    private Integer year;
}
