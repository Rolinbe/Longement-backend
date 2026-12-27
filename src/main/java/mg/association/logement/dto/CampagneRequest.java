package mg.association.logement.dto;

import java.time.LocalDate;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CampagneRequest(
    @NotBlank @Size(max = 120) String libelle,
    @NotNull LocalDate dateDebut,
    @NotNull LocalDate dateFin,
    @Size(max = 1000) String description,
    @Valid List<ConditionEligibiliteRequest> conditions
) {}
