package mg.association.logement.dto;

import mg.association.logement.enums.StatutLogement;

public record LogementResponse(Long id, String code, String adresse, String description,
                               StatutLogement statut, long nombreChambres) {}
