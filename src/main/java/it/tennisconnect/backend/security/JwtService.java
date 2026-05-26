// ─────────────────────────────────────────────────────────────────────────────
// FILE: security/JwtService.java
// ─────────────────────────────────────────────────────────────────────────────
package it.tennisconnect.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import it.tennisconnect.backend.entities.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    @Value("${tc.jwt.secret}")
    private String secret;

    @Value("${tc.jwt.issuer:tennisconnect-backend}")
    private String issuer;

    @Value("${tc.jwt.expiration-minutes:1440}")
    private long expirationMinutes;

    /** Genera il token JWT per l'utente loggato. */
    public String generateToken(User user) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("role",  user.getRole().name())
                .issuer(issuer)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMinutes * 60_000L))
                .signWith(key())
                .compact();
    }

    /** Estrae l'email dal token. */
    public String extractEmail(String token) {
        return claims(token).get("email", String.class);
    }

    /** Verifica che il token sia valido e non scaduto. */
    public boolean isValid(String token) {
        try {
            Claims c = claims(token);
            return !c.getExpiration().before(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims claims(String token) {
        return Jwts.parser().verifyWith(key()).build()
                .parseSignedClaims(token).getPayload();
    }

    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}
