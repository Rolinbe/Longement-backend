package mg.association.logement.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import mg.association.logement.dto.*;
import mg.association.logement.entity.Campagne;
import mg.association.logement.entity.ConditionEligibilite;
import mg.association.logement.enums.StatutCampagne;
import mg.association.logement.repository.CampagneRepository;
import mg.association.logement.repository.ConditionEligibiliteRepository;

@Service
@Transactional
public class CampagneService {
    private final CampagneRepository campagnes;
    private final ConditionEligibiliteRepository conditions;

    public CampagneService(CampagneRepository campagnes, ConditionEligibiliteRepository conditions) {
        this.campagnes = campagnes;
        this.conditions = conditions;
    }

    @Transactional(readOnly = true)
    public List<CampagneResponse> lister() {
        return campagnes.findAll().stream()
            .sorted((a, b) -> b.getDateDebut().compareTo(a.getDateDebut()))
            .map(this::reponse).toList();
    }

    @Transactional(readOnly = true)
    public CampagneResponse obtenir(Long id) { return reponse(trouver(id)); }

    public CampagneResponse creer(CampagneRequest request) {
        verifierDates(request);
        String libelle = request.libelle().trim();
        if (campagnes.existsByLibelleIgnoreCase(libelle))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une campagne porte déjà ce nom.");
        Campagne campagne = new Campagne();
        appliquer(campagne, request);
        campagne.setStatut(StatutCampagne.BROUILLON);
        campagne = campagnes.save(campagne);
        enregistrerConditions(campagne, request.conditions());
        return reponse(campagne);
    }

    public CampagneResponse modifier(Long id, CampagneRequest request) {
        verifierDates(request);
        Campagne campagne = trouver(id);
        if (campagne.getStatut() != StatutCampagne.BROUILLON)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Seules les campagnes en brouillon peuvent être modifiées.");
        String libelle = request.libelle().trim();
        if (campagnes.existsByLibelleIgnoreCaseAndIdNot(libelle, id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une campagne porte déjà ce nom.");
        appliquer(campagne, request);
        campagnes.save(campagne);
        conditions.deleteAllByCampagneId(id);
        enregistrerConditions(campagne, request.conditions());
        return reponse(campagne);
    }

    public CampagneResponse changerStatut(Long id, StatutCampagne statut) {
        Campagne campagne = trouver(id);
        if (campagne.getStatut() == StatutCampagne.CLOTUREE)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette campagne est déjà clôturée.");
        if (statut == StatutCampagne.EN_COURS) {
            if (campagne.getStatut() != StatutCampagne.BROUILLON)
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette campagne ne peut pas être activée.");
            if (campagnes.existsByStatut(StatutCampagne.EN_COURS))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Une autre campagne est déjà en cours. Clôturez-la avant d'en activer une nouvelle.");
        } else if (statut == StatutCampagne.CLOTUREE) {
            if (campagne.getStatut() != StatutCampagne.EN_COURS)
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Seule une campagne en cours peut être clôturée.");
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Transition de statut non autorisée.");
        }
        campagne.setStatut(statut);
        return reponse(campagnes.save(campagne));
    }

    private void appliquer(Campagne c, CampagneRequest r) {
        c.setLibelle(r.libelle().trim());
        c.setDateDebut(r.dateDebut());
        c.setDateFin(r.dateFin());
        c.setDescription(r.description() == null ? null : r.description().trim());
    }

    private void verifierDates(CampagneRequest r) {
        if (r.dateDebut() != null && r.dateFin() != null && !r.dateFin().isAfter(r.dateDebut()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La date de fin doit être postérieure à la date de début.");
    }

    private void enregistrerConditions(Campagne c, List<ConditionEligibiliteRequest> liste) {
        if (liste == null) return;
        for (ConditionEligibiliteRequest r : liste) {
            ConditionEligibilite condition = new ConditionEligibilite();
            condition.setLibelle(r.libelle().trim());
            condition.setDescription(r.description() == null ? null : r.description().trim());
            condition.setObligatoire(r.obligatoire());
            condition.setCampagne(c);
            conditions.save(condition);
        }
    }

    private Campagne trouver(Long id) {
        return campagnes.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Campagne introuvable."));
    }

    private CampagneResponse reponse(Campagne c) {
        List<ConditionEligibiliteResponse> liste = conditions.findAllByCampagneIdOrderByIdAsc(c.getId())
            .stream().map(x -> new ConditionEligibiliteResponse(x.getId(), x.getLibelle(), x.getDescription(), x.isObligatoire())).toList();
        return new CampagneResponse(c.getId(), c.getLibelle(), c.getDateDebut(), c.getDateFin(),
            c.getDescription(), c.getStatut(), liste);
    }
}
