package it.tennisconnect.backend.external.mailgun;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Servizio email Tennis Connect.
 * Se Mailgun non è configurato (enabled=false), logga senza crashare.
 */
@Service
public class MailgunService {

    private static final Logger log = LoggerFactory.getLogger(MailgunService.class);

    private final Optional<MailgunClient> client;

    public MailgunService(Optional<MailgunClient> client) {
        this.client = client;
    }

    /**
     * Invia l'email di benvenuto dopo la registrazione.
     * Chiamata da AuthService.register().
     */
    public void sendWelcome(String email, String firstName) {
        String subject = "🎾 Benvenuto in Tennis Connect, " + firstName + "!";
        String html = """
                <div style="font-family:sans-serif;max-width:600px;margin:0 auto;background:#02020a;color:#fff;padding:40px;border-radius:16px;border:1px solid rgba(0,229,255,0.2)">
                    <h1 style="color:#00e5ff;font-size:2rem;margin-bottom:8px">🎾 Tennis Connect</h1>
                    <p style="color:#8888aa;margin-bottom:24px">La piattaforma premium per gli appassionati di tennis ATP</p>
                    <hr style="border-color:rgba(0,229,255,0.1);margin-bottom:24px">
                    <p>Ciao <strong>%s</strong>,</p>
                    <p>Benvenuto in <strong style="color:#00e5ff">Tennis Connect</strong>! Il tuo account è stato creato con successo.</p>
                    <p>Ora puoi:</p>
                    <ul>
                        <li>Leggere gli articoli del magazine ATP</li>
                        <li>Scoprire le schede dei top player</li>
                        <li>Seguire i tornei e i risultati</li>
                        <li>Lasciare commenti sugli articoli</li>
                    </ul>
                    <p style="margin-top:32px;color:#8888aa;font-size:0.85rem">Tennis Connect — ATP World Tour Platform 2026</p>
                </div>
                """.formatted(firstName);

        if (client.isPresent()) {
            try {
                client.get().send(email, subject, html);
                log.info("Email di benvenuto inviata a {}", email);
            } catch (Exception ex) {
                log.warn("Mailgun: invio fallito per {} — {}", email, ex.getMessage());
            }
        } else {
            log.info("[Mailgun disabilitato] Email di benvenuto per {} non inviata", email);
        }
    }
}
