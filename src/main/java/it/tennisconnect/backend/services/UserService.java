package it.tennisconnect.backend.services;

import it.tennisconnect.backend.dto.UserDTOs;
import it.tennisconnect.backend.entities.User;
import it.tennisconnect.backend.exceptions.ApiExceptions;
import it.tennisconnect.backend.external.cloudinary.CloudinaryService;
import it.tennisconnect.backend.mappers.MapperUtils;
import it.tennisconnect.backend.repositories.UserRepository;
import it.tennisconnect.backend.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class UserService {

    private final UserRepository users;
    private final CloudinaryService cloudinary;

    public UserService(UserRepository users, CloudinaryService cloudinary) {
        this.users     = users;
        this.cloudinary = cloudinary;
    }

    /** Profilo utente autenticato. */
    public UserDTOs.UserResponse getMe() {
        return MapperUtils.userToResponse(SecurityUtils.currentUser());
    }

    /** Aggiorna firstName / lastName dell'utente autenticato. */
    @Transactional
    public UserDTOs.UserResponse updateMe(UserDTOs.UpdateUserRequest req) {
        User user = SecurityUtils.currentUser();

        if (req.firstName() != null && !req.firstName().isBlank())
            user.setFirstName(req.firstName());
        if (req.lastName() != null && !req.lastName().isBlank())
            user.setLastName(req.lastName());

        users.save(user);
        return MapperUtils.userToResponse(user);
    }

    /**
     * Carica l'avatar su Cloudinary e salva l'URL nel profilo.
     * PATCH /api/users/me/avatar — richiede autenticazione.
     */
    @Transactional
    public UserDTOs.UserResponse uploadAvatar(MultipartFile file) {
        User user = SecurityUtils.currentUser();

        // ── API Esterna: upload su Cloudinary ─────────────────────────────────
        String url = cloudinary.uploadImage(file);
        user.setProfileImageUrl(url);
        users.save(user);

        return MapperUtils.userToResponse(user);
    }

    /** Lista utenti registrati negli ultimi 30 giorni (solo ADMIN). */
    public List<UserDTOs.UserResponse> getRecentUsers() {
        return users.findRecentlyRegistered()
                .stream()
                .map(MapperUtils::userToResponse)
                .toList();
    }
}
