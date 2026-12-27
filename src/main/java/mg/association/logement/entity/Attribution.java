package mg.association.logement.entity;

import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mg.association.logement.enums.StatutAttribution;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "attributions", uniqueConstraints = @UniqueConstraint(name = "uk_attribution_membre_campagne", columnNames = {"membre_id", "campagne_id"}))
public class Attribution {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "date_attribution", nullable = false) private LocalDate dateAttribution = LocalDate.now();
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private StatutAttribution statut = StatutAttribution.ACTIVE;
    @Column(length = 1000) private String motif;
    @Column(name = "membre_deja_heberge") private Boolean membreDejaHeberge;
    @Column(name = "numero_porte", length = 30) private String numeroPorte;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "membre_id", nullable = false) private Membre membre;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "chambre_id", nullable = false) private Chambre chambre;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "campagne_id", nullable = false) private Campagne campagne;
}
