package mg.association.logement.service;

import java.io.IOException;
import java.nio.file.*;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DocumentStorageService {
    private static final Set<String> CARD_EXTENSIONS = Set.of("jpg", "jpeg", "png", "pdf");
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png");
    private final Path root;

    public DocumentStorageService(@Value("${app.storage.documents-dir:${user.home}/.local/share/logisassociation/documents}") String directory) {
        this.root = Paths.get(directory).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
            try {
                Files.setPosixFilePermissions(root, Set.of(
                    java.nio.file.attribute.PosixFilePermission.OWNER_READ,
                    java.nio.file.attribute.PosixFilePermission.OWNER_WRITE,
                    java.nio.file.attribute.PosixFilePermission.OWNER_EXECUTE
                ));
            } catch (UnsupportedOperationException ignored) { }
        } catch (IOException ex) {
            throw new IllegalStateException("Impossible de préparer le stockage privé des documents.", ex);
        }
    }

    public String store(MultipartFile file, boolean imageOnly, long maxBytes) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Veuillez sélectionner un fichier.");
        }
        if (file.getSize() > maxBytes) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Le fichier dépasse la taille autorisée.");
        }
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
        if (!(imageOnly ? IMAGE_EXTENSIONS : CARD_EXTENSIONS).contains(ext)) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                imageOnly ? "Formats acceptés : JPG, JPEG ou PNG." : "Formats acceptés : JPG, JPEG, PNG ou PDF.");
        }
        String mime = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        boolean mimeOk = switch (ext) {
            case "jpg", "jpeg" -> mime.equals("image/jpeg");
            case "png" -> mime.equals("image/png");
            case "pdf" -> mime.equals("application/pdf");
            default -> false;
        };
        if (!mimeOk || !signatureValide(file, ext)) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Le contenu du fichier ne correspond pas au format annoncé.");
        }
        String stored = UUID.randomUUID() + "." + ext;
        Path target = root.resolve(stored).normalize();
        if (!target.getParent().equals(root)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nom de fichier invalide.");
        }
        try {
            file.transferTo(target);
            try {
                Files.setPosixFilePermissions(target, Set.of(
                    java.nio.file.attribute.PosixFilePermission.OWNER_READ,
                    java.nio.file.attribute.PosixFilePermission.OWNER_WRITE
                ));
            } catch (UnsupportedOperationException ignored) { }
            return stored;
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Échec de l'enregistrement du document.");
        }
    }

    private boolean signatureValide(MultipartFile file, String ext) {
        try (var input = file.getInputStream()) {
            byte[] bytes = input.readNBytes(8);
            return switch (ext) {
                case "jpg", "jpeg" -> bytes.length >= 3 && (bytes[0] & 0xff) == 0xff
                    && (bytes[1] & 0xff) == 0xd8 && (bytes[2] & 0xff) == 0xff;
                case "png" -> bytes.length == 8 && (bytes[0] & 0xff) == 0x89
                    && bytes[1] == 0x50 && bytes[2] == 0x4e && bytes[3] == 0x47
                    && bytes[4] == 0x0d && bytes[5] == 0x0a && bytes[6] == 0x1a && bytes[7] == 0x0a;
                case "pdf" -> bytes.length >= 5 && bytes[0] == 0x25 && bytes[1] == 0x50
                    && bytes[2] == 0x44 && bytes[3] == 0x46 && bytes[4] == 0x2d;
                default -> false;
            };
        } catch (IOException ex) {
            return false;
        }
    }

    public Path resolve(String storedName) {
        if (storedName == null || !storedName.matches("[a-f0-9-]{36}\\.(jpg|jpeg|png|pdf)")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document introuvable.");
        }
        Path file = root.resolve(storedName).normalize();
        if (!file.getParent().equals(root) || !Files.isRegularFile(file)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document introuvable.");
        }
        return file;
    }

    public void deleteQuietly(String storedName) {
        if (storedName == null) return;
        try { Files.deleteIfExists(resolve(storedName)); }
        catch (Exception ignored) { }
    }
}
