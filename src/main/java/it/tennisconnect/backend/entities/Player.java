package it.tennisconnect.backend.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * Tabella 6: players
 * Tennisti del circuito ATP gestibili dagli admin.
 */
@Entity
@Table(name = "players")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 80)
    private String firstName;

    @Column(nullable = false, length = 80)
    private String lastName;

    /** Posizione nel ranking ATP (1 = numero 1 al mondo). */
    @Column(nullable = false)
    private Integer ranking;

    @Column(nullable = false, length = 80)
    private String country;

    /** Emoji bandiera, es. "🇮🇹". */
    @Column(length = 10)
    private String flag;

    /** Età del giocatore. */
    private Integer age;

    /** Altezza, es. "188 cm". */
    @Column(length = 20)
    private String height;

    /** Mano dominante: "Destro" / "Mancino". */
    @Column(length = 20)
    private String dominantHand;

    /** Numero totale titoli vinti. */
    private Integer titles;

    /** Numero Grand Slam vinti. */
    private Integer grandSlams;

    /** URL immagine giocatore (caricata su Cloudinary). */
    @Column(length = 500)
    private String imageUrl;
}
