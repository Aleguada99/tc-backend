package it.tennisconnect.backend.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Tabella 8: matches
 * Incontro tra due giocatori all'interno di un torneo.
 */
@Entity
@Table(name = "matches")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Torneo in cui si è giocata la partita. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tournament_id", nullable = false)
    private Tournament tournament;

    /** Primo giocatore (solitamente vincitore per convenzione). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player1_id", nullable = false)
    private Player player1;

    /** Secondo giocatore. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player2_id", nullable = false)
    private Player player2;

    /** Punteggio testuale, es. "6-3 7-5 6-4". */
    @Column(length = 100)
    private String score;

    /** Data in cui si è disputata la partita. */
    private LocalDate matchDate;

    /** Round del torneo, es. "Finale", "Semifinale". */
    @Column(length = 60)
    private String round;
}
