package mg.association.logement.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import mg.association.logement.dto.AttributionRequest;
import mg.association.logement.dto.AttributionResponse;
import mg.association.logement.entity.*;
import mg.association.logement.enums.*;
import mg.association.logement.repository.*;

@Service
@Transactional
public class AttributionService {
    private final AttributionRepository attributions;
    private final CampagneRepository campagnes;
    private final MembreRepository membres;
    private final ChambreRepository chambres;

    public AttributionService(AttributionRepository attributions, CampagneRepository campagnes, MembreRepository membres, ChambreRepository chambres) {
        this.attributions = attributions; this.campagnes = campagnes; this.membres = membres; this.chambres = chambres;
    }

    @Transactional(readOnly = true)
    public List<AttributionResponse> lister() { return attributions.findAllByOrderByDateAttributionDescIdDesc().stream().map(this::reponse).toList(); }

    public AttributionResponse creer(AttributionRequest request) {
        Campagne campagne = campagnes.findById(request.campagneId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Campagne introuvable."));
        if (campagne.getStatut() != StatutCampagne.EN_COURS) throw new ResponseStatusException(HttpStatus.CONFLICT, "La campagne doit être en cours pour effectuer une attribution.");
        if (!request.conditionsVerifiees()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Veuillez confirmer que les conditions d'éligibilité ont été vérifiées.");
        Membre membre = membres.findById(request.membreId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Membre introuvable."));
        if (membre.getStatut() != StatutMembre.ACTIF) throw new ResponseStatusException(HttpStatus.CONFLICT, "Seuls les membres actifs peuvent recevoir une attribution.");
        if (attributions.existsByMembreIdAndCampagneId(membre.getId(), campagne.getId())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce membre possède déjà une attribution dans cette campagne.");
        Chambre chambre = chambres.findById(request.chambreId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chambre introuvable."));
        if (chambre.getStatut() != StatutChambre.DISPONIBLE) throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette chambre n'est pas disponible.");
        if (chambre.getTypeChambre() == null) throw new ResponseStatusException(HttpStatus.CONFLICT, "Veuillez d'abord définir la partie AESNA et sa capacité dans le module Chambres.");
        if (chambre.getLogement().getStatut() != StatutLogement.ACTIF) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce logement est inactif.");
        if (chambre.getTypeChambre() == TypeChambre.PREFAT_BAS || chambre.getTypeChambre() == TypeChambre.AIGLE)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette ancienne chambre doit être remplacée par une chambre Port distincte.");
        long occupees = attributions.compterPlacesOccupees(chambre.getId(), StatutAttribution.ACTIVE);
        long capacite = chambre.getTypeChambre().getCapacite();
        if (occupees >= capacite) throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette chambre ne dispose plus de places disponibles.");
        Attribution attribution = new Attribution();
        attribution.setDateAttribution(LocalDate.now()); attribution.setStatut(StatutAttribution.ACTIVE);
        attribution.setMotif(request.motif() == null ? null : request.motif().trim());
        attribution.setNumeroPorte(null);
        attribution.setCampagne(campagne); attribution.setMembre(membre); attribution.setChambre(chambre);
        return reponse(attributions.save(attribution));
    }

    public AttributionResponse modifier(Long id, AttributionRequest request) {
        Attribution attribution = attributions.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attribution introuvable."));
        if (attribution.getStatut() != StatutAttribution.ACTIVE) throw new ResponseStatusException(HttpStatus.CONFLICT, "Seule une attribution active peut être modifiée.");
        Campagne campagne = campagnes.findById(request.campagneId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Campagne introuvable."));
        if (campagne.getStatut() != StatutCampagne.EN_COURS) throw new ResponseStatusException(HttpStatus.CONFLICT, "La campagne doit être en cours pour modifier une attribution.");
        if (!request.conditionsVerifiees()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Veuillez confirmer que les conditions d'éligibilité ont été vérifiées.");
        Membre membre = membres.findById(request.membreId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Membre introuvable."));
        if (membre.getStatut() != StatutMembre.ACTIF) throw new ResponseStatusException(HttpStatus.CONFLICT, "Seuls les membres actifs peuvent recevoir une attribution.");
        if (attributions.existsByMembreIdAndCampagneIdAndIdNot(membre.getId(), campagne.getId(), id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce membre possède déjà une attribution dans cette campagne.");
        Chambre chambre = chambres.findById(request.chambreId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chambre introuvable."));
        if (chambre.getStatut() != StatutChambre.DISPONIBLE) throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette chambre n'est pas disponible.");
        if (chambre.getTypeChambre() == null) throw new ResponseStatusException(HttpStatus.CONFLICT, "Veuillez d'abord définir la partie AESNA et sa capacité dans le module Chambres.");
        if (chambre.getLogement().getStatut() != StatutLogement.ACTIF) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce logement est inactif.");
        if (chambre.getTypeChambre() == TypeChambre.PREFAT_BAS || chambre.getTypeChambre() == TypeChambre.AIGLE)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette ancienne chambre doit être remplacée par une chambre Port distincte.");
        long occupees = attributions.compterPlacesOccupees(chambre.getId(), StatutAttribution.ACTIVE);
        long capacite = chambre.getTypeChambre().getCapacite();
        boolean memeChambre = attribution.getChambre().getId().equals(chambre.getId());
        if (memeChambre ? occupees > capacite : occupees >= capacite) throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette chambre ne dispose plus de places disponibles.");
        attribution.setCampagne(campagne); attribution.setMembre(membre); attribution.setChambre(chambre);
        attribution.setMotif(request.motif() == null ? null : request.motif().trim());
        attribution.setNumeroPorte(null);
        return reponse(attributions.save(attribution));
    }

    public AttributionResponse annuler(Long id, Boolean membreDejaHeberge) {
        Attribution attribution = attributions.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attribution introuvable."));
        if (attribution.getStatut() != StatutAttribution.ACTIVE) throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette attribution n'est plus active.");
        if (membreDejaHeberge == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Veuillez préciser si le membre a déjà été hébergé.");
        attribution.setMembreDejaHeberge(membreDejaHeberge);
        attribution.setStatut(StatutAttribution.ANNULEE);
        return reponse(attributions.save(attribution));
    }

    public AttributionResponse terminer(Long id) {
        Attribution attribution = attributions.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attribution introuvable."));
        if (attribution.getStatut() != StatutAttribution.ACTIVE) throw new ResponseStatusException(HttpStatus.CONFLICT, "Seule une attribution active peut être terminée.");
        attribution.setStatut(StatutAttribution.TERMINEE);
        return reponse(attributions.save(attribution));
    }

    public AttributionResponse reactiver(Long id) {
        Attribution attribution = attributions.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attribution introuvable."));
        if (attribution.getStatut() != StatutAttribution.ANNULEE) throw new ResponseStatusException(HttpStatus.CONFLICT, "Seule une attribution annulée peut être réactivée.");
        Campagne campagne = attribution.getCampagne();
        if (campagne.getStatut() != StatutCampagne.EN_COURS) throw new ResponseStatusException(HttpStatus.CONFLICT, "Impossible de réactiver : la campagne n'est pas en cours.");
        Membre membre = attribution.getMembre();
        if (membre.getStatut() != StatutMembre.ACTIF) throw new ResponseStatusException(HttpStatus.CONFLICT, "Impossible de réactiver : le membre n'est pas actif.");
        if (attributions.existsByMembreIdAndCampagneIdAndStatutAndIdNot(membre.getId(), campagne.getId(), StatutAttribution.ACTIVE, id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce membre possède déjà une attribution active dans cette campagne.");
        Chambre chambre = attribution.getChambre();
        if (chambre.getStatut() != StatutChambre.DISPONIBLE) throw new ResponseStatusException(HttpStatus.CONFLICT, "Impossible de réactiver : la chambre n'est pas disponible.");
        if (chambre.getTypeChambre() == null) throw new ResponseStatusException(HttpStatus.CONFLICT, "La capacité de cette chambre n'est pas définie.");
        if (chambre.getLogement().getStatut() != StatutLogement.ACTIF) throw new ResponseStatusException(HttpStatus.CONFLICT, "Impossible de réactiver : le logement est inactif.");
        if (chambre.getTypeChambre() == TypeChambre.PREFAT_BAS || chambre.getTypeChambre() == TypeChambre.AIGLE)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette ancienne chambre ne peut pas recevoir de nouvelle attribution.");
        long occupees = attributions.compterPlacesOccupees(chambre.getId(), StatutAttribution.ACTIVE);
        long capacite = chambre.getTypeChambre().getCapacite();
        if (occupees >= capacite) throw new ResponseStatusException(HttpStatus.CONFLICT, "Impossible de réactiver : cette chambre ne dispose plus de places disponibles.");
        attribution.setStatut(StatutAttribution.ACTIVE);
        return reponse(attributions.save(attribution));
    }

    private AttributionResponse reponse(Attribution a) {
        Chambre c = a.getChambre();
        long occupees = attributions.compterPlacesOccupees(c.getId(), StatutAttribution.ACTIVE);
        long capacite = c.getTypeChambre() == null ? c.getCapacite() : c.getTypeChambre().getCapacite();
        return new AttributionResponse(a.getId(), a.getDateAttribution(), a.getStatut(), a.getMotif(), a.getNumeroPorte(),
            a.getCampagne().getId(), a.getCampagne().getLibelle(), a.getMembre().getId(),
            a.getMembre().getNom() + " " + a.getMembre().getPrenom(), c.getId(), c.getNumero(),
            c.getLogement().getAdresse(), c.getLogement().getNom(), c.getTypeChambre(), occupees, capacite,
            Math.max(0, capacite - occupees));
    }
}
