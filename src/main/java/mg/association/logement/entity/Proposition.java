package mg.association.logement.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mg.association.logement.enums.StatutProposition;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "propositions_bot", indexes = {
    @Index(name = "idx_proposition_statut_date", columnList = "statut, date_creation"),
    @Index(name = "idx_proposition_campagne", columnList = "campagne_id"),
    @Index(name = "idx_proposition_membre", columnList = "membre_id"),
    @Index(name = "idx_proposition_chambre", columnList = "chambre_id")
})
public class Proposition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    @Column(name = "date_decision")
    private LocalDateTime dateDecision;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutProposition statut = StatutProposition.EN_ATTENTE;

    @Column(name = "motif_decision", length = 1000)
    private String motifDecision;

    @Column(name = "responsable_email", length = 180)
    private String responsableEmail;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membre_id", nullable = false)
    private Membre membre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chambre_id", nullable = false)
    private Chambre chambre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "campagne_id", nullable = false)
    private Campagne campagne;

    @PrePersist
    private void initialiserDateCreation() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
    }
}
