package mg.association.logement.entity;

import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mg.association.logement.enums.StatutCampagne;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name = "campagnes")
public class Campagne {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 120) private String libelle;
    @Column(name = "date_debut", nullable = false) private LocalDate dateDebut;
    @Column(name = "date_fin", nullable = false) private LocalDate dateFin;
    @Column(length = 1000) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private StatutCampagne statut = StatutCampagne.BROUILLON;
    @PrePersist @PreUpdate
    private void verifierPeriode() {
        if (dateDebut != null && dateFin != null && !dateFin.isAfter(dateDebut)) {
            throw new IllegalStateException("La date de fin doit être postérieure à la date de début.");
        }
    }
}
