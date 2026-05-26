package it.tennisconnect.backend.security;

import it.tennisconnect.backend.entities.User;
import it.tennisconnect.backend.exceptions.ApiExceptions;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

/**
 * Utility statica per recuperare l'utente autenticato dal SecurityContext.
 */
public final class SecurityUtils {
    private SecurityUtils() {}

    /** Restituisce l'utente corrente o lancia Unauthorized se non autenticato. */
    public static User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new ApiExceptions.Unauthorized("Utente non autenticato");
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof User user) return user;
        throw new ApiExceptions.Unauthorized("Utente non valido nel contesto di sicurezza");
    }

    /** Restituisce l'UUID dell'utente corrente. */
    public static UUID currentUserId() {
        return currentUser().getId();
    }
}
