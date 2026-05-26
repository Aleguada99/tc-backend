package it.tennisconnect.backend.services;

import it.tennisconnect.backend.dto.AuthDTOs;
import it.tennisconnect.backend.dto.UserDTOs;
import it.tennisconnect.backend.entities.User;
import it.tennisconnect.backend.entities.enums.Role;
import it.tennisconnect.backend.exceptions.ApiExceptions;
import it.tennisconnect.backend.external.mailgun.MailgunService;
import it.tennisconnect.backend.mappers.MapperUtils;
import it.tennisconnect.backend.repositories.UserRepository;
import it.tennisconnect.backend.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final MailgunService mail;

    public AuthService(UserRepository users,
                       PasswordEncoder encoder,
                       JwtService jwt,
                       MailgunService mail) {
        this.users   = users;
        this.encoder = encoder;
        this.jwt     = jwt;
        this.mail    = mail;
    }

    /** Registra un nuovo utente con ruolo USER. */
    @Transactional
    public AuthDTOs.AuthResponse register(AuthDTOs.RegisterRequest req) {
        if (users.existsByEmail(req.email())) {
            throw new ApiExceptions.Conflict("Email già registrata: " + req.email());
        }

        User user = User.builder()
                .email(req.email())
                .password(encoder.encode(req.password()))
                .firstName(req.firstName())
                .lastName(req.lastName())
                .registrationDate(LocalDate.now())
                .role(Role.ROLE_USER)
                .build();

        users.save(user);

        // ── API Esterna: invio email di benvenuto via Mailgun ──────────────────
        mail.sendWelcome(user.getEmail(), user.getFirstName());

        String token = jwt.generateToken(user);
        return new AuthDTOs.AuthResponse(token, MapperUtils.userToResponse(user));
    }

    /** Login: verifica credenziali e restituisce il token JWT. */
    public AuthDTOs.AuthResponse login(AuthDTOs.LoginRequest req) {
        User user = users.findByEmail(req.email())
                .orElseThrow(() -> new ApiExceptions.Unauthorized("Credenziali non valide"));

        if (!encoder.matches(req.password(), user.getPassword())) {
            throw new ApiExceptions.Unauthorized("Credenziali non valide");
        }

        String token = jwt.generateToken(user);
        return new AuthDTOs.AuthResponse(token, MapperUtils.userToResponse(user));
    }

    /** Restituisce il profilo dell'utente autenticato. */
    public UserDTOs.UserResponse me(User user) {
        return MapperUtils.userToResponse(user);
    }
}
