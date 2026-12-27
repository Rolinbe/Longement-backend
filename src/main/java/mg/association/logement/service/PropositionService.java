package mg.association.logement.service;

import java.text.Normalizer;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import mg.association.logement.dto.PropositionResponse;
import mg.association.logement.entity.*;
import mg.association.logement.enums.*;
import mg.association.logement.repository.*;

@Service
@Transactional
public class PropositionService {
    private static final List<String> ORDRE_PROMOTIONS = List.of(
        "Miray", "Cristal", "Vanille", "Doré", "Nepénthèse",
        "Narval", "Cygne", "Wolf", "Hirondelle"
    );
    private static final List<StatutProposition> STATUTS_BLOQUANTS =
        List.of(StatutProposition.EN_ATTENTE, StatutProposition.ACCEPTEE, StatutProposition.REFUSEE);

    private final PropositionRepository propositions;
    private final AttributionRepository attributions;
    private final CampagneRepository campagnes;
    private final MembreRepository membres;
    private final ChambreRepository chambres;
    private final AttributionService attributionService;

    public PropositionService(PropositionRepository propositions, AttributionRepository attributions,
            CampagneRepository campagnes, MembreRepository membres, ChambreRepository chambres,
            AttributionService attributionService) {
        this.propositions = propositions; this.attributions = attributions;
        this.campagnes = campagnes; this.membres = membres; this.chambres = chambres;
        this.attributionService = attributionService;
    }

    @Transactional(readOnly = true)
    public List<PropositionResponse> listerEnAttente() {
        return propositions.findAllByStatutOrderByDateCreationAsc(StatutProposition.EN_ATTENTE)
            .stream().map(this::reponse).toList();
    }

    public PropositionResponse accepter(Long id) {
        Proposition proposition = propositions.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Proposition introuvable."));
        if (proposition.getStatut() != StatutProposition.EN_ATTENTE)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette proposition a déjà été traitée.");

        // La création réelle passe par les mêmes contrôles que le module Attributions.
        attributionService.creer(new mg.association.logement.dto.AttributionRequest(
            proposition.getCampagne().getId(), proposition.getMembre().getId(),
            proposition.getChambre().getId(), true, "Attribution issue d'une proposition de l'assistant AESNA."
        ));
        proposition.setStatut(StatutProposition.ACCEPTEE);
        proposition.setDateDecision(java.time.LocalDateTime.now());
        return reponse(propositions.save(proposition));
    }

    public PropositionResponse refuser(Long id, String motif) {
        Proposition proposition = propositions.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Proposition introuvable."));
        if (proposition.getStatut() != StatutProposition.EN_ATTENTE)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette proposition a déjà été traitée.");
        proposition.setStatut(StatutProposition.REFUSEE);
        proposition.setDateDecision(java.time.LocalDateTime.now());
        proposition.setMotifDecision(motif == null || motif.isBlank() ? "Proposition refusée par le responsable." : motif.trim());
        PropositionResponse resultat = reponse(propositions.save(proposition));
        // La place libérée déclenche immédiatement la recherche du prochain membre prioritaire.
        // Si la campagne vient d'être clôturée, le refus reste néanmoins bien enregistré.
        try {
            generer();
        } catch (ResponseStatusException e) {
            if (e.getStatusCode() != HttpStatus.CONFLICT) throw e;
        }
        return resultat;
    }

    /** Génère une proposition par place libre, sans créer d'attribution réelle. */
    public List<PropositionResponse> generer() {
        Campagne campagne = campagnes.findAll().stream()
            .filter(c -> c.getStatut() == StatutCampagne.EN_COURS).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                "Aucune campagne n'est actuellement en cours."));

        Set<Long> membresDejaProposes = new HashSet<>();
        Set<Long> membresDejaHeberges = new HashSet<>();
        for (Attribution a : attributions.findAll()) {
            Long membreId = a.getMembre().getId();
            if (a.getStatut() == StatutAttribution.ACTIVE || a.getStatut() == StatutAttribution.TERMINEE
                    || (a.getStatut() == StatutAttribution.ANNULEE && !Boolean.FALSE.equals(a.getMembreDejaHeberge()))) {
                // Les anciennes annulations sans réponse enregistrée restent exclues par prudence.
                membresDejaHeberges.add(membreId);
            }
        }
        for (Proposition p : propositions.findAll()) {
            if (p.getCampagne().getId().equals(campagne.getId())
                    && STATUTS_BLOQUANTS.contains(p.getStatut())) membresDejaProposes.add(p.getMembre().getId());
        }

        List<Membre> candidats = membres.findByStatutOrderByNomAscPrenomAsc(StatutMembre.ACTIF).stream()
            .filter(m -> !membresDejaHeberges.contains(m.getId()))
            .filter(m -> !membresDejaProposes.contains(m.getId()))
            .sorted(Comparator.comparingInt((Membre m) -> rangPromotion(m.getPromotion()))
                .thenComparing(m -> valeur(m.getNom()), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(m -> valeur(m.getPrenom()), String.CASE_INSENSITIVE_ORDER))
            .toList();

        List<Chambre> chambresDisponibles = chambres.findAllByOrderByLogementNomAscNumeroAsc().stream()
            .filter(c -> c.getStatut() == StatutChambre.DISPONIBLE)
            .filter(c -> c.getTypeChambre() != null)
            .filter(c -> c.getTypeChambre() != TypeChambre.PREFAT_BAS && c.getTypeChambre() != TypeChambre.AIGLE)
            .filter(c -> c.getLogement().getStatut() == StatutLogement.ACTIF)
            .toList();

        List<PropositionResponse> creees = new ArrayList<>();
        int indexCandidat = 0;
        for (Chambre chambre : chambresDisponibles) {
            long occupees = attributions.compterPlacesOccupees(chambre.getId(), StatutAttribution.ACTIVE);
            long enAttente = propositions.countByChambreIdAndCampagneIdAndStatut(
                chambre.getId(), campagne.getId(), StatutProposition.EN_ATTENTE);
            long placesLibres = Math.max(0, chambre.getTypeChambre().getCapacite() - occupees - enAttente);
            for (long place = 0; place < placesLibres && indexCandidat < candidats.size(); place++) {
                Membre membre = candidats.get(indexCandidat++);
                Proposition proposition = new Proposition();
                proposition.setMembre(membre); proposition.setChambre(chambre); proposition.setCampagne(campagne);
                proposition.setStatut(StatutProposition.EN_ATTENTE);
                creees.add(reponse(propositions.save(proposition)));
            }
        }
        return creees;
    }

    private int rangPromotion(String promotion) {
        if (promotion == null || promotion.isBlank()) return Integer.MAX_VALUE;
        int index = ORDRE_PROMOTIONS.stream().map(this::normaliser)
            .toList().indexOf(normaliser(promotion));
        return index < 0 ? Integer.MAX_VALUE : index;
    }

    private String normaliser(String texte) {
        return Normalizer.normalize(texte.trim(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    private String valeur(String s) { return s == null ? "" : s.trim(); }

    private PropositionResponse reponse(Proposition p) {
        Membre m = p.getMembre(); Chambre c = p.getChambre();
        return new PropositionResponse(p.getId(), p.getDateCreation(), p.getStatut(),
            m.getId(), m.getNom() + " " + m.getPrenom(), m.getPromotion(), m.getAnneePromotion(),
            c.getId(), c.getNumero(), c.getLogement().getNom(), p.getCampagne().getId(), p.getCampagne().getLibelle());
    }
}
