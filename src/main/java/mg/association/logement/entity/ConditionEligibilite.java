package mg.association.logement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name = "conditions_eligibilite")
public class ConditionEligibilite {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 150) private String libelle;
    @Column(length = 1000) private String description;
    @Column(nullable = false) private boolean obligatoire = true;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "campagne_id", nullable = false)
    private Campagne campagne;
}
