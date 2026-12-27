package mg.association.logement.dto;

import java.time.LocalDate;
import mg.association.logement.enums.StatutMembre;

public record MembreResponse(
    Long id,
    String nom,
    String prenom,
    String numeroTelephone,
    String numeroCin,
    String numeroEtudiant,
    String filiere,
    String promotion,
    String anneePromotion,
    LocalDate dateInscription,
    StatutMembre statut,
    boolean signatureFournie
) {}
