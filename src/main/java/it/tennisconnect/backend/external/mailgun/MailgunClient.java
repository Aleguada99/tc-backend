// ─────────────────────────────────────────────────────────────────────────────
// FILE: external/mailgun/MailgunClient.java
// ─────────────────────────────────────────────────────────────────────────────
package it.tennisconnect.backend.external.mailgun;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.Base64;

/**
 * Client HTTP per l'API Mailgun.
 * Attivo solo se tc.mailgun.enabled=true in application.properties.
 */
@Component
@ConditionalOnProperty(prefix = "tc.mailgun", name = "enabled", havingValue = "true")
public class MailgunClient {

    private final RestClient restClient;
    private final MailgunProperties props;

    public MailgunClient(MailgunProperties props) {
        this.props = props;
        String credentials = Base64.getEncoder().encodeToString(("api:" + props.getApiKey()).getBytes());
        this.restClient = RestClient.builder()
                .baseUrl("https://api.mailgun.net/v3/" + props.getDomain())
                .defaultHeader("Authorization", "Basic " + credentials)
                .build();
    }

    /**
     * Invia un'email tramite Mailgun.
     *
     * @param to      destinatario
     * @param subject oggetto
     * @param html    corpo HTML
     */
    public void send(String to, String subject, String html) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("from",    props.getFrom());
        form.add("to",      to);
        form.add("subject", subject);
        form.add("html",    html);

        restClient.post()
                .uri("/messages")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .toBodilessEntity();
    }
}
