package it.tennisconnect.backend.controllers;

import it.tennisconnect.backend.dto.AuthDTOs;
import it.tennisconnect.backend.dto.UserDTOs;
import it.tennisconnect.backend.entities.User;
import it.tennisconnect.backend.security.SecurityUtils;
import it.tennisconnect.backend.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** POST /api/auth/register — registrazione pubblica */
    @PostMapping("/register")
    public AuthDTOs.AuthResponse register(@Valid @RequestBody AuthDTOs.RegisterRequest req) {
        return authService.register(req);
    }

    /** POST /api/auth/login — login con email+password */
    @PostMapping("/login")
    public AuthDTOs.AuthResponse login(@Valid @RequestBody AuthDTOs.LoginRequest req) {
        return authService.login(req);
    }

    /** GET /api/auth/me — profilo utente corrente (richiede JWT) */
    @GetMapping("/me")
    public UserDTOs.UserResponse me() {
        User user = SecurityUtils.currentUser();
        return authService.me(user);
    }
}
