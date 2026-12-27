package mg.association.logement.dto;

import jakarta.validation.constraints.NotNull;

public record AnnulationAttributionRequest(@NotNull Boolean membreDejaHeberge) {}
