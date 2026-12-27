package mg.association.logement.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mg.association.logement.enums.ResultatVerification;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "verifications_eligibilite", uniqueConstraints = @UniqueConstraint(name = "uk_verification_membre_condition", columnNames = {"membre_id", "condition_id"}))
public class VerificationEligibilite {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private ResultatVerification resultat = ResultatVerification.EN_ATTENTE;
    @Column(length = 1000) private String commentaire;
    @Column(name = "date_verification", nullable = false) private LocalDateTime dateVerification = LocalDateTime.now();
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "membre_id", nullable = false) private Membre membre;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "condition_id", nullable = false) private ConditionEligibilite condition;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "utilisateur_id", nullable = false) private Utilisateur verificateur;
}
