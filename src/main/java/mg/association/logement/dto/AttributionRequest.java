package mg.association.logement.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AttributionRequest(
    @NotNull Long campagneId,
    @NotNull Long membreId,
    @NotNull Long chambreId,
    boolean conditionsVerifiees,
    @Size(max = 1000) String motif
) {}
