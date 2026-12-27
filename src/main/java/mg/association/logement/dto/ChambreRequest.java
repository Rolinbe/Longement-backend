package mg.association.logement.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import mg.association.logement.enums.StatutChambre;
import mg.association.logement.enums.TypeChambre;

public record ChambreRequest(
    @NotBlank @Size(max = 30) String numero,
    @NotNull TypeChambre typeChambre,
    @Size(max = 500) String description,
    @NotNull Long logementId,
    @NotNull StatutChambre statut
) {}
