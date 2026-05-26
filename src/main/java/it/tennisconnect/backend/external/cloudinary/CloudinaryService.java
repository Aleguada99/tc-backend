package it.tennisconnect.backend.external.cloudinary;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import it.tennisconnect.backend.exceptions.ApiExceptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * Servizio per l'upload delle immagini su Cloudinary.
 * Usato per il profilo utente (/api/users/me/avatar)
 * e per le immagini dei giocatori (/api/players/{id}/image).
 */
@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;

    @Value("${tc.cloudinary.cloud-name:}")
    private String cloudName;

    @Value("${tc.cloudinary.api-key:}")
    private String apiKey;

    @Value("${tc.cloudinary.api-secret:}")
    private String apiSecret;

    @Value("${tc.cloudinary.folder:tennisconnect}")
    private String folder;

    public CloudinaryService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    /** Carica un file immagine e restituisce la secure_url di Cloudinary. */
    public String uploadImage(MultipartFile file) {
        validateConfigured();
        validateFile(file);
        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap("folder", folder, "resource_type", "image")
            );
            Object url = result.get("secure_url");
            if (url == null) url = result.get("url");
            if (url == null) throw new ApiExceptions.ExternalService("Cloudinary non ha restituito un URL");
            return url.toString();
        } catch (Exception ex) {
            throw new ApiExceptions.ExternalService("Upload Cloudinary fallito: " + ex.getMessage());
        }
    }

    private void validateConfigured() {
        if (isBlank(cloudName) || isBlank(apiKey) || isBlank(apiSecret)) {
            throw new ApiExceptions.BadRequest(
                    "Cloudinary non configurato. Imposta le variabili CLOUDINARY_* in application.properties.");
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty())
            throw new ApiExceptions.BadRequest("File obbligatorio");
        if (file.getSize() > 5_000_000)
            throw new ApiExceptions.BadRequest("File troppo grande (max 5MB)");
        String ct = file.getContentType();
        if (ct == null || !(ct.equalsIgnoreCase("image/jpeg")
                         || ct.equalsIgnoreCase("image/png")
                         || ct.equalsIgnoreCase("image/webp")))
            throw new ApiExceptions.BadRequest("Solo immagini JPG/PNG/WEBP accettate");
    }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }
}
