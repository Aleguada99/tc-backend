// ─────────────────────────────────────────────────────────────────────────────
// FILE: external/mailgun/MailgunProperties.java
// ─────────────────────────────────────────────────────────────────────────────
package it.tennisconnect.backend.external.mailgun;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "tc.mailgun")
public class MailgunProperties {
    private boolean enabled = false;
    private String apiKey   = "";
    private String domain   = "";
    private String from     = "";

    public boolean isEnabled()      { return enabled; }
    public void setEnabled(boolean e){ this.enabled = e; }
    public String getApiKey()       { return apiKey; }
    public void setApiKey(String k) { this.apiKey = k; }
    public String getDomain()       { return domain; }
    public void setDomain(String d) { this.domain = d; }
    public String getFrom()         { return from; }
    public void setFrom(String f)   { this.from = f; }
}
