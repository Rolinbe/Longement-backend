package mg.association.logement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mg.association.logement.enums.StatutChambre;
import mg.association.logement.enums.TypeChambre;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "chambres", uniqueConstraints = @UniqueConstraint(name = "uk_chambre_logement_partie", columnNames = {"logement_id", "type_chambre"}))
public class Chambre {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 30) private String numero;
    @Column(nullable = false) private Integer capacite;
    @Enumerated(EnumType.STRING) @Column(length = 30) private TypeChambre typeChambre;
    @Column(length = 500) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 25) private StatutChambre statut = StatutChambre.DISPONIBLE;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "logement_id", nullable = false)
    private Logement logement;
}
