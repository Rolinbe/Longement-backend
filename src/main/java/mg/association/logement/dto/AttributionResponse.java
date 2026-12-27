package mg.association.logement.dto;

import java.time.LocalDate;
import mg.association.logement.enums.StatutAttribution;
import mg.association.logement.enums.TypeChambre;

public record AttributionResponse(Long id, LocalDate dateAttribution, StatutAttribution statut,
    String motif, String numeroPorte, Long campagneId, String campagne, Long membreId, String membre,
    Long chambreId, String chambre, String logement, String codeLogement, TypeChambre typeChambre,
    long placesOccupees, long capacite, long placesDisponibles) {}
