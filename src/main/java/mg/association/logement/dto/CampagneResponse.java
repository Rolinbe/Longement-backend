package mg.association.logement.dto;

import java.time.LocalDate;
import java.util.List;
import mg.association.logement.enums.StatutCampagne;

public record CampagneResponse(Long id, String libelle, LocalDate dateDebut, LocalDate dateFin,
                               String description, StatutCampagne statut,
                               List<ConditionEligibiliteResponse> conditions) {}
