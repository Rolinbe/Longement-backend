package mg.association.logement.service;

import java.nio.file.Path;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import mg.association.logement.entity.Membre;
import mg.association.logement.enums.TypeSignature;
import mg.association.logement.repository.MembreRepository;

@Service
@Transactional
public class MembreDocumentService {
    private final MembreRepository membres;
    private final DocumentStorageService storage;

    public MembreDocumentService(MembreRepository membres, DocumentStorageService storage) {
        this.membres = membres;
        this.storage = storage;
    }

    public void enregistrerSignature(Long id, MultipartFile fichier) {
        Membre membre = trouver(id);
        String nouveau = storage.store(fichier, true, 2L * 1024 * 1024);
        String ancien = membre.getSignatureRef();
        membre.setSignatureRef(nouveau);
        membre.setTypeSignature(TypeSignature.IMAGE_IMPORTEE);
        membres.save(membre);
        storage.deleteQuietly(ancien);
    }

    @Transactional(readOnly = true)
    public Path signature(Long id) {
        Membre membre = trouver(id);
        if (membre.getSignatureRef() == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Signature non enregistrée.");
        return storage.resolve(membre.getSignatureRef());
    }

    private Membre trouver(Long id) {
        return membres.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Membre introuvable."));
    }
}
