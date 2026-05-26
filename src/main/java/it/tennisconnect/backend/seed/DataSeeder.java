package it.tennisconnect.backend.seed;

import it.tennisconnect.backend.entities.Player;
import it.tennisconnect.backend.entities.Tournament;
import it.tennisconnect.backend.entities.User;
import it.tennisconnect.backend.entities.enums.Role;
import it.tennisconnect.backend.entities.enums.Surface;
import it.tennisconnect.backend.entities.publication.Article;
import it.tennisconnect.backend.repositories.ArticleRepository;
import it.tennisconnect.backend.repositories.PlayerRepository;
import it.tennisconnect.backend.repositories.TournamentRepository;
import it.tennisconnect.backend.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Popola il database con dati iniziali all'avvio dell'applicazione.
 * Se i dati esistono già, non li ricrea (idempotente).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository       users;
    private final PlayerRepository     players;
    private final TournamentRepository tournaments;
    private final ArticleRepository    articles;
    private final PasswordEncoder      encoder;

    public DataSeeder(UserRepository users,
                      PlayerRepository players,
                      TournamentRepository tournaments,
                      ArticleRepository articles,
                      PasswordEncoder encoder) {
        this.users       = users;
        this.players     = players;
        this.tournaments = tournaments;
        this.articles    = articles;
        this.encoder     = encoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedPlayers();
        seedTournaments();
        seedArticles();
    }

    // ── Users ─────────────────────────────────────────────────────────────────

    private void seedUsers() {
        seedUser("admin@tennisconnect.it",  "Admin123!",  "Admin",    "TC",      Role.ROLE_ADMIN);
        seedUser("editor@tennisconnect.it", "Editor123!", "Luca",     "Rossi",   Role.ROLE_EDITOR);
        seedUser("user@tennisconnect.it",   "User123!",   "Mario",    "Bianchi", Role.ROLE_USER);
    }

    private void seedUser(String email, String rawPass, String first, String last, Role role) {
        if (!users.existsByEmail(email)) {
            users.save(User.builder()
                    .email(email)
                    .password(encoder.encode(rawPass))
                    .firstName(first)
                    .lastName(last)
                    .registrationDate(LocalDate.now())
                    .role(role)
                    .build());
            log.info("[Seed] Utente creato: {} ({})", email, role);
        }
    }

    // ── Players ───────────────────────────────────────────────────────────────

    private void seedPlayers() {
        if (players.count() > 0) return;

        players.save(Player.builder()
                .firstName("Jannik").lastName("Sinner")
                .ranking(1).country("Italia").flag("🇮🇹")
                .age(23).height("188 cm").dominantHand("Destro")
                .titles(24).grandSlams(2).build());

        players.save(Player.builder()
                .firstName("Carlos").lastName("Alcaraz")
                .ranking(2).country("Spagna").flag("🇪🇸")
                .age(21).height("185 cm").dominantHand("Destro")
                .titles(19).grandSlams(4).build());

        players.save(Player.builder()
                .firstName("Novak").lastName("Djokovic")
                .ranking(3).country("Serbia").flag("🇷🇸")
                .age(37).height("188 cm").dominantHand("Destro")
                .titles(99).grandSlams(24).build());

        players.save(Player.builder()
                .firstName("Alexander").lastName("Zverev")
                .ranking(4).country("Germania").flag("🇩🇪")
                .age(27).height("198 cm").dominantHand("Destro")
                .titles(21).grandSlams(0).build());

        players.save(Player.builder()
                .firstName("Daniil").lastName("Medvedev")
                .ranking(5).country("Russia").flag("🇷🇺")
                .age(28).height("198 cm").dominantHand("Destro")
                .titles(20).grandSlams(1).build());

        players.save(Player.builder()
                .firstName("Holger").lastName("Rune")
                .ranking(6).country("Danimarca").flag("🇩🇰")
                .age(21).height("188 cm").dominantHand("Destro")
                .titles(6).grandSlams(0).build());

        log.info("[Seed] {} giocatori creati", players.count());
    }

    // ── Tournaments ───────────────────────────────────────────────────────────

    private void seedTournaments() {
        if (tournaments.count() > 0) return;

        tournaments.save(Tournament.builder()
                .name("Roland Garros").location("Parigi, Francia")
                .surface(Surface.CLAY).year(2026).build());

        tournaments.save(Tournament.builder()
                .name("Wimbledon").location("Londra, Inghilterra")
                .surface(Surface.GRASS).year(2026).build());

        tournaments.save(Tournament.builder()
                .name("US Open").location("New York, USA")
                .surface(Surface.HARD).year(2026).build());

        tournaments.save(Tournament.builder()
                .name("Australian Open").location("Melbourne, Australia")
                .surface(Surface.HARD).year(2026).build());

        log.info("[Seed] {} tornei creati", tournaments.count());
    }

    // ── Articles ──────────────────────────────────────────────────────────────

    private void seedArticles() {
        if (articles.count() > 0) return;

        User admin = users.findByEmail("admin@tennisconnect.it").orElse(null);
        User editor = users.findByEmail("editor@tennisconnect.it").orElse(null);
        if (admin == null) return;

        seedArticle("L'Era di Sinner: Come Ha Conquistato il Mondo",
                "Jannik Sinner ha scritto la storia del tennis italiano con una stagione straordinaria. " +
                "Il suo rovescio bimane, considerato uno dei migliori del circuito, gli permette di dominare " +
                "da fondo campo con una combinazione unica di potenza e precisione che pochi rivali riescono " +
                "a contrastare. La sua ascesa dalla terra battuta delle valli valdostane ai vertici del " +
                "ranking mondiale è una storia di dedizione assoluta al perfezionamento tecnico e mentale.",
                "Analisi", "5 min", admin);

        seedArticle("Roland Garros 2026: Chi Dominerà la Terra Rossa?",
                "Quest'anno il Roland Garros si preannuncia come uno dei tornei più avvincenti degli ultimi " +
                "decenni. Con Sinner che ha dimostrato di poter vincere su qualsiasi superficie e Alcaraz che " +
                "sulla terra si esalta come pochi, la battaglia per il titolo parigino promette scintille. " +
                "I bookmaker danno i due come favoriti assoluti, ma non si può dimenticare Zverev.",
                "Grand Slam", "4 min", editor != null ? editor : admin);

        seedArticle("La Filosofia del Servizio: Tecnica e Potenza",
                "Il servizio rimane il colpo più importante nel tennis moderno. L'analisi biomeccanica dei " +
                "top player rivela come la velocità della testa della racchetta, il timing e la coordinazione " +
                "corporea siano elementi cruciali per generare servizi superiori ai 220 km/h mantenendo " +
                "al contempo un'alta percentuale di prime. Scopriamo le tecniche dei più grandi servitori.",
                "Tecnica", "6 min", editor != null ? editor : admin);

        seedArticle("Wimbledon 2026: Preview Sull'Erba di Londra",
                "L'erba di Wimbledon conserva ancora il fascino dei grandi tornei classici. Quest'anno, " +
                "con le nuove regole sulla qualità del rimbalzo, si prospetta un torneo ancora più " +
                "spettacolare. Chi riuscirà ad adattare meglio il proprio gioco a questa superficie " +
                "così diversa da tutte le altre? Le analisi pre-torneo sono entusiasmanti.",
                "Grand Slam", "5 min", editor != null ? editor : admin);

        log.info("[Seed] {} articoli creati", articles.count());
    }

    private void seedArticle(String title, String content, String category, String readTime, User author) {
        Article a = new Article();
        a.setTitle(title);
        a.setContent(content);
        a.setCategory(category);
        a.setReadTime(readTime);
        a.setAuthor(author);
        articles.save(a);
    }
}
