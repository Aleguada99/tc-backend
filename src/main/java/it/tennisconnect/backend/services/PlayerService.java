package it.tennisconnect.backend.services;

import it.tennisconnect.backend.dto.PlayerDTOs;
import it.tennisconnect.backend.entities.Player;
import it.tennisconnect.backend.exceptions.ApiExceptions;
import it.tennisconnect.backend.external.cloudinary.CloudinaryService;
import it.tennisconnect.backend.mappers.MapperUtils;
import it.tennisconnect.backend.repositories.PlayerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Service
public class PlayerService {

    private final PlayerRepository players;
    private final CloudinaryService cloudinary;

    public PlayerService(PlayerRepository players, CloudinaryService cloudinary) {
        this.players   = players;
        this.cloudinary = cloudinary;
    }

    /** Tutti i giocatori ordinati per ranking (usa query richiesta dal prof). */
    @Transactional(readOnly = true)
    public List<PlayerDTOs.PlayerResponse> findAll() {
        return players.findAllByOrderByRankingAsc()
                .stream()
                .map(MapperUtils::playerToResponse)
                .toList();
    }

    /** Filtra per paese. */
    @Transactional(readOnly = true)
    public List<PlayerDTOs.PlayerResponse> findByCountry(String country) {
        return players.findByCountryIgnoreCaseOrderByRankingAsc(country)
                .stream()
                .map(MapperUtils::playerToResponse)
                .toList();
    }

    /** Ricerca per nome/cognome. */
    @Transactional(readOnly = true)
    public List<PlayerDTOs.PlayerResponse> search(String q) {
        return players.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(q, q)
                .stream()
                .map(MapperUtils::playerToResponse)
                .toList();
    }

    /** Dettaglio singolo giocatore. */
    @Transactional(readOnly = true)
    public PlayerDTOs.PlayerResponse findById(UUID id) {
        return players.findById(id)
                .map(MapperUtils::playerToResponse)
                .orElseThrow(() -> new ApiExceptions.NotFound("Giocatore non trovato: " + id));
    }

    /** Crea un giocatore (solo ROLE_ADMIN). */
    @Transactional
    public PlayerDTOs.PlayerResponse create(PlayerDTOs.PlayerRequest req) {
        Player player = Player.builder()
                .firstName(req.firstName())
                .lastName(req.lastName())
                .ranking(req.ranking())
                .country(req.country())
                .flag(req.flag())
                .age(req.age())
                .height(req.height())
                .dominantHand(req.dominantHand())
                .titles(req.titles() != null ? req.titles() : 0)
                .grandSlams(req.grandSlams() != null ? req.grandSlams() : 0)
                .build();
        players.save(player);
        return MapperUtils.playerToResponse(player);
    }

    /** Aggiorna un giocatore (solo ROLE_ADMIN). */
    @Transactional
    public PlayerDTOs.PlayerResponse update(UUID id, PlayerDTOs.PlayerRequest req) {
        Player player = players.findById(id)
                .orElseThrow(() -> new ApiExceptions.NotFound("Giocatore non trovato: " + id));

        if (req.firstName()    != null) player.setFirstName(req.firstName());
        if (req.lastName()     != null) player.setLastName(req.lastName());
        if (req.ranking()      != null) player.setRanking(req.ranking());
        if (req.country()      != null) player.setCountry(req.country());
        if (req.flag()         != null) player.setFlag(req.flag());
        if (req.age()          != null) player.setAge(req.age());
        if (req.height()       != null) player.setHeight(req.height());
        if (req.dominantHand() != null) player.setDominantHand(req.dominantHand());
        if (req.titles()       != null) player.setTitles(req.titles());
        if (req.grandSlams()   != null) player.setGrandSlams(req.grandSlams());

        players.save(player);
        return MapperUtils.playerToResponse(player);
    }

    /**
     * Carica l'immagine di un giocatore su Cloudinary.
     * POST /api/players/{id}/image — solo ROLE_ADMIN.
     */
    @Transactional
    public PlayerDTOs.PlayerResponse uploadImage(UUID id, MultipartFile file) {
        Player player = players.findById(id)
                .orElseThrow(() -> new ApiExceptions.NotFound("Giocatore non trovato: " + id));

        // ── API Esterna: upload su Cloudinary ─────────────────────────────────
        String url = cloudinary.uploadImage(file);
        player.setImageUrl(url);
        players.save(player);

        return MapperUtils.playerToResponse(player);
    }

    /** Elimina un giocatore (solo ROLE_ADMIN). */
    @Transactional
    public void delete(UUID id) {
        if (!players.existsById(id))
            throw new ApiExceptions.NotFound("Giocatore non trovato: " + id);
        players.deleteById(id);
    }
}
