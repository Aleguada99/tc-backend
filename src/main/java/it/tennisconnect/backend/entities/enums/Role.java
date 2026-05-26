package it.tennisconnect.backend.entities.enums;

/**
 * Ruoli del sistema Tennis Connect.
 *
 * ROLE_USER   → lettura completa + commenti + aggiornamento proprio avatar
 * ROLE_EDITOR → USER + creazione/modifica/eliminazione di Article e Video
 * ROLE_ADMIN  → EDITOR + gestione completa di Player, Tournament, Match
 */
public enum Role {
    ROLE_USER,
    ROLE_EDITOR,
    ROLE_ADMIN
}
