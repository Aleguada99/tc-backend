// ─────────────────────────────────────────────────────────────────────────────
// FILE: dto/AuthDTOs.java
// ─────────────────────────────────────────────────────────────────────────────
package it.tennisconnect.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDTOs {
    private AuthDTOs() {}

    public record RegisterRequest(
            @Email(message = "Email non valida")
            @NotBlank(message = "Email obbligatoria")
            String email,

            @NotBlank(message = "Password obbligatoria")
            @Size(min = 6, max = 72, message = "Password: minimo 6 caratteri")
            String password,

            @NotBlank(message = "Nome obbligatorio")
            @Size(max = 80)
            String firstName,

            @NotBlank(message = "Cognome obbligatorio")
            @Size(max = 80)
            String lastName
    ) {}

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password
    ) {}

    public record AuthResponse(
            String token,
            UserDTOs.UserResponse user
    ) {}
}
