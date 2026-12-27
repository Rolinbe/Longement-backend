package mg.association.logement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MembreRequest(
    @NotBlank @Size(max = 80) String nom,
    @NotBlank @Size(max = 100) String prenom,
    @NotBlank @Size(max = 25) String numeroTelephone,
    @NotBlank @Pattern(regexp = "^[0-9]{12}$", message = "La CIN doit contenir exactement 12 chiffres.") String numeroCin,
    @NotBlank @Size(max = 40) String numeroEtudiant,
    @NotBlank @Size(max = 120) String filiere,
    @NotBlank @Size(max = 80) String promotion,
    @NotBlank @Pattern(regexp = "^[0-9]{4}-[0-9]{4}$", message = "L’année de promotion doit être au format AAAA-AAAA, par exemple 2024-2025.") @Size(max = 9) String anneePromotion
) {}
