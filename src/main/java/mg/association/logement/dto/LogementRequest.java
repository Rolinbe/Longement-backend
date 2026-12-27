package mg.association.logement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LogementRequest(
    @NotBlank @Size(max = 30)
    @Pattern(regexp = "^[A-Za-z]+-[0-9]+$", message = "Le code doit respecter le format O-10, J-05 ou G-03.")
    String code,
    @NotBlank @Size(max = 255) String adresse,
    @Size(max = 1000) String description
) {}
