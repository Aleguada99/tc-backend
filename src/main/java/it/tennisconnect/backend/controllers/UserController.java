package it.tennisconnect.backend.controllers;

import it.tennisconnect.backend.dto.UserDTOs;
import it.tennisconnect.backend.exceptions.ApiExceptions;
import it.tennisconnect.backend.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    /** GET /api/users/me */
    @GetMapping("/me")
    public UserDTOs.UserResponse me() {
        return users.getMe();
    }

    /** PATCH /api/users/me */
    @PatchMapping("/me")
    public UserDTOs.UserResponse updateMe(@Valid @RequestBody UserDTOs.UpdateUserRequest req) {
        return users.updateMe(req);
    }

    /**
     * PATCH /api/users/me/avatar
     * Postman: Body → form-data → key="file" (type File)
     * Carica l'immagine su Cloudinary e salva l'URL nel profilo.
     */
    @PatchMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserDTOs.UserResponse uploadAvatar(@RequestPart("file") MultipartFile file) {
        if (file == null || file.isEmpty())
            throw new ApiExceptions.BadRequest("File obbligatorio");
        return users.uploadAvatar(file);
    }

    /**
     * GET /api/users/recent — solo ADMIN
     * Usa la query native SQL: utenti registrati negli ultimi 30 giorni.
     */
    @GetMapping("/recent")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserDTOs.UserResponse> recentUsers() {
        return users.getRecentUsers();
    }
}
