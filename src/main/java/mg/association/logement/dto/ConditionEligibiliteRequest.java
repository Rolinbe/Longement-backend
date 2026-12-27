package mg.association.logement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConditionEligibiliteRequest(
    @NotBlank @Size(max = 150) String libelle,
    @Size(max = 1000) String description,
    boolean obligatoire
) {}
