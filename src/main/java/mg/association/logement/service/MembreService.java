package mg.association.logement.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import mg.association.logement.dto.MembreRequest;
import mg.association.logement.dto.MembreResponse;
import mg.association.logement.entity.Membre;
import mg.association.logement.enums.StatutMembre;
import mg.association.logement.enums.StatutAttribution;
import mg.association.logement.repository.AttributionRepository;
import mg.association.logement.repository.MembreRepository;

@Service
@Transactional
public class MembreService {
    private final MembreRepository repository;
    private final AttributionRepository attributions;

    public MembreService(MembreRepository repository, AttributionRepository attributions) {
        this.repository = repository;
        this.attributions = attributions;
    }

    @Transactional(readOnly = true)
    public List<MembreResponse> lister() {
        return repository.findAllByOrderByNomAscPrenomAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MembreResponse trouver(Long id) {
        return toResponse(getMembre(id));
    }

    public MembreResponse creer(MembreRequest request) {
        verifierUnicite(request, null);
        Membre membre = new Membre();
        appliquer(membre, request);
        return toResponse(repository.save(membre));
    }

    public MembreResponse modifier(Long id, MembreRequest request) {
        Membre membre = getMembre(id);
        verifierUnicite(request, id);
        appliquer(membre, request);
        return toResponse(repository.save(membre));
    }

    public MembreResponse archiver(Long id) {
        Membre membre = getMembre(id);
        if (membre.getStatut() == StatutMembre.ARCHIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce membre est déjà archivé.");
        }
        // Seules les attributions encore actives sont annulées. Les attributions
        // terminées et leur historique restent strictement inchangés.
        List<mg.association.logement.entity.Attribution> attributionsActives =
            attributions.findAllByMembreIdAndStatut(membre.getId(), StatutAttribution.ACTIVE);
        for (mg.association.logement.entity.Attribution attribution : attributionsActives) {
            attribution.setMembreDejaHeberge(true);
            attribution.setStatut(StatutAttribution.ANNULEE);
        }
        attributions.saveAll(attributionsActives);
        membre.setStatut(StatutMembre.ARCHIVE);
        return toResponse(repository.save(membre));
    }

    public MembreResponse desarchiver(Long id) {
        Membre membre = getMembre(id);
        if (membre.getStatut() != StatutMembre.ARCHIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce membre n'est pas archivé.");
        }
        membre.setStatut(StatutMembre.ACTIF);
        return toResponse(repository.save(membre));
    }

    private void verifierUnicite(MembreRequest request, Long id) {
        boolean cinUtilisee = id == null
            ? repository.existsByNumeroCin(request.numeroCin())
            : repository.existsByNumeroCinAndIdNot(request.numeroCin(), id);
        if (cinUtilisee) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette CIN est déjà utilisée.");
        }
        String numeroEtudiant = request.numeroEtudiant().trim();
        boolean numeroUtilise = id == null
            ? repository.existsByNumeroEtudiant(numeroEtudiant)
            : repository.existsByNumeroEtudiantAndIdNot(numeroEtudiant, id);
        if (numeroUtilise) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce numéro d'étudiant est déjà utilisé.");
        }
    }

    private Membre getMembre(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Membre introuvable."));
    }

    private void appliquer(Membre membre, MembreRequest request) {
        membre.setNom(request.nom().trim());
        membre.setPrenom(request.prenom().trim());
        membre.setNumeroTelephone(request.numeroTelephone().trim());
        membre.setNumeroCin(request.numeroCin().trim());
        membre.setNumeroEtudiant(request.numeroEtudiant().trim());
        membre.setFiliere(request.filiere().trim());
        membre.setPromotion(request.promotion().trim());
        membre.setAnneePromotion(request.anneePromotion().trim());
    }

    private MembreResponse toResponse(Membre membre) {
        return new MembreResponse(
            membre.getId(), membre.getNom(), membre.getPrenom(),
            membre.getNumeroTelephone(), membre.getNumeroCin(),
            membre.getNumeroEtudiant(), membre.getFiliere(), membre.getPromotion(), membre.getAnneePromotion(), membre.getDateInscription(),
            membre.getStatut(),
            membre.getSignatureRef() != null && !membre.getSignatureRef().isBlank()
        );
    }
}
