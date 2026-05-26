package it.tennisconnect.backend.controllers;

import it.tennisconnect.backend.dto.PlayerDTOs;
import it.tennisconnect.backend.exceptions.ApiExceptions;
import it.tennisconnect.backend.services.PlayerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    private final PlayerService players;

    public PlayerController(PlayerService players) {
        this.players = players;
    }

    /** GET /api/players — ordinati per ranking (query richiesta dal prof) */
    @GetMapping
    public List<PlayerDTOs.PlayerResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String country) {

        if (country != null && !country.isBlank())
            return players.findByCountry(country);
        if (q != null && !q.isBlank())
            return players.search(q);
        return players.findAll();
    }

    /** GET /api/players/{id} */
    @GetMapping("/{id}")
    public PlayerDTOs.PlayerResponse getById(@PathVariable UUID id) {
        return players.findById(id);
    }

    /** POST /api/players — solo ADMIN */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public PlayerDTOs.PlayerResponse create(@Valid @RequestBody PlayerDTOs.PlayerRequest req) {
        return players.create(req);
    }

    /** PUT /api/players/{id} — solo ADMIN */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public PlayerDTOs.PlayerResponse update(@PathVariable UUID id,
                                             @Valid @RequestBody PlayerDTOs.PlayerRequest req) {
        return players.update(id, req);
    }

    /**
     * POST /api/players/{id}/image — solo ADMIN
     * Postman: Body → form-data → key="file" (type File)
     */
    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public PlayerDTOs.PlayerResponse uploadImage(@PathVariable UUID id,
                                                  @RequestPart("file") MultipartFile file) {
        if (file == null || file.isEmpty())
            throw new ApiExceptions.BadRequest("File obbligatorio");
        return players.uploadImage(id, file);
    }

    /** DELETE /api/players/{id} — solo ADMIN */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {
        players.delete(id);
    }
}
