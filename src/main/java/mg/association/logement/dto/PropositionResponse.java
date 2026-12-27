package mg.association.logement.dto;

import java.time.LocalDateTime;
import mg.association.logement.enums.StatutProposition;

public record PropositionResponse(
    Long id, LocalDateTime dateCreation, StatutProposition statut,
    Long membreId, String membre, String promotion, String anneePromotion,
    Long chambreId, String chambre, String logement, Long campagneId, String campagne
) {}
