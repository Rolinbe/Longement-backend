package mg.association.logement.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import mg.association.logement.dto.ChambreRequest;
import mg.association.logement.dto.ChambreResponse;
import mg.association.logement.entity.Chambre;
import mg.association.logement.entity.Logement;
import mg.association.logement.enums.StatutAttribution;
import mg.association.logement.enums.TypeChambre;
import mg.association.logement.repository.AttributionRepository;
import mg.association.logement.repository.ChambreRepository;
import mg.association.logement.repository.LogementRepository;

@Service
@Transactional
public class ChambreService {
    private final ChambreRepository repository;
    private final LogementRepository logementRepository;
    private final AttributionRepository attributionRepository;

    public ChambreService(ChambreRepository repository, LogementRepository logementRepository,
                          AttributionRepository attributionRepository) {
        this.repository = repository;
        this.logementRepository = logementRepository;
        this.attributionRepository = attributionRepository;
    }

    @Transactional(readOnly = true)
    public List<ChambreResponse> lister(Long logementId) {
        List<Chambre> chambres = logementId == null
            ? repository.findAllByOrderByLogementNomAscNumeroAsc()
            : repository.findAllByLogementIdOrderByNumeroAsc(logementId);
        return chambres.stream().map(this::reponse).toList();
    }

    public ChambreResponse creer(ChambreRequest request) {
        Logement logement = trouverLogement(request.logementId());
        verifierLogementActif(logement);
        verifierCodeLogement(request, logement);
        verifierReglePortesPrefat(request, logement);
        verifierNumero(request, null);
        Chambre chambre = new Chambre();
        appliquer(chambre, request, logement);
        return reponse(repository.save(chambre));
    }

    public ChambreResponse modifier(Long id, ChambreRequest request) {
        Chambre chambre = trouverChambre(id);
        Logement logement = trouverLogement(request.logementId());
        verifierLogementActif(logement);
        verifierCodeLogement(request, logement);
        verifierReglePortesPrefat(request, logement);
        verifierNumero(request, id);
        long occupees = placesOccupees(id);
        if (request.typeChambre().getCapacite() < occupees) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Ce type de chambre ne peut accueillir que " + request.typeChambre().getCapacite() + " personnes, alors que " + occupees + " place(s) sont déjà occupées.");
        }
        appliquer(chambre, request, logement);
        return reponse(repository.save(chambre));
    }

    private void appliquer(Chambre chambre, ChambreRequest request, Logement logement) {
        chambre.setNumero(request.numero().trim());
        chambre.setTypeChambre(request.typeChambre());
        chambre.setCapacite(request.typeChambre().getCapacite());
        chambre.setDescription(request.description() == null ? null : request.description().trim());
        chambre.setStatut(request.statut());
        chambre.setLogement(logement);
    }

    private void verifierCodeLogement(ChambreRequest request, Logement logement) {
        if (!logement.getNom().equalsIgnoreCase(request.numero().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Le numéro de chambre doit correspondre au code du logement sélectionné.");
        }
    }

    private void verifierReglePortesPrefat(ChambreRequest request, Logement logement) {
        String code = logement.getNom().trim().toUpperCase();
        TypeChambre type = request.typeChambre();
        boolean autorise = switch (code) {
            case "H-09" -> type == TypeChambre.PREFAT_PORT1;
            case "G-02" -> type == TypeChambre.PREFAT_PORT1 || type == TypeChambre.AIGLE_PORT4;
            case "F-06" -> type == TypeChambre.AIGLE_PORT4;
            case "F-012" -> type == TypeChambre.PREFAT_PORT3 || type == TypeChambre.AIGLE_PORT4 || type == TypeChambre.AIGLE_PORT5;
            default -> true;
        };
        if (!autorise) {
            String message = switch (code) {
                case "H-09" -> "Le logement H-09 possède uniquement Préfat Port 1.";
                case "G-02" -> "Le logement G-02 possède Préfat Port 1 et Aigle Port 4.";
                case "F-06" -> "Le logement F-06 possède uniquement Aigle Port 4.";
                case "F-012" -> "Le logement F-012 possède Préfat Port 3, Aigle Port 4 et Aigle Port 5.";
                default -> "Type de chambre non autorisé pour ce logement.";
            };
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }

    private void verifierNumero(ChambreRequest request, Long id) {
        String numero = request.numero().trim();
        boolean existe = id == null
            ? repository.existsByLogementIdAndTypeChambre(request.logementId(), request.typeChambre())
            : repository.existsByLogementIdAndTypeChambreAndIdNot(request.logementId(), request.typeChambre(), id);
        if (existe) throw new ResponseStatusException(HttpStatus.CONFLICT,
            "Cette partie de chambre existe déjà dans ce logement.");
    }

    private void verifierLogementActif(Logement logement) {
        if (logement.getStatut() != mg.association.logement.enums.StatutLogement.ACTIF)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Impossible d'ajouter une chambre à un logement inactif.");
    }

    private Chambre trouverChambre(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chambre introuvable."));
    }

    private Logement trouverLogement(Long id) {
        return logementRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Logement introuvable."));
    }

    private long placesOccupees(Long chambreId) {
        return attributionRepository.compterPlacesOccupees(chambreId, StatutAttribution.ACTIVE);
    }

    private ChambreResponse reponse(Chambre chambre) {
        long occupees = placesOccupees(chambre.getId());
        long capacite = chambre.getTypeChambre() == null ? chambre.getCapacite() : chambre.getTypeChambre().getCapacite();
        long disponibles = Math.max(0, capacite - occupees);
        return new ChambreResponse(chambre.getId(), chambre.getNumero(), (int) capacite, chambre.getTypeChambre(),
            chambre.getDescription(), chambre.getStatut(), chambre.getLogement().getId(),
            chambre.getLogement().getAdresse(), chambre.getLogement().getNom(), occupees, disponibles);
    }
}
