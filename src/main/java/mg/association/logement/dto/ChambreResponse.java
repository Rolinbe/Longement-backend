package mg.association.logement.dto;

import mg.association.logement.enums.StatutChambre;
import mg.association.logement.enums.TypeChambre;

public record ChambreResponse(Long id, String numero, Integer capacite, TypeChambre typeChambre, String description,
                              StatutChambre statut, Long logementId, String logementNom, String logementCode,
                              long placesOccupees, long placesDisponibles) {}
