package mg.association.logement.entity;

import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mg.association.logement.enums.StatutMembre;
import mg.association.logement.enums.TypeSignature;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "membres", uniqueConstraints = {
    @UniqueConstraint(name = "uk_membre_cin", columnNames = "numero_cin"),
    @UniqueConstraint(name = "uk_membre_numero_etudiant", columnNames = "numero_etudiant")
})
public class Membre {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 80) private String nom;
    @Column(nullable = false, length = 100) private String prenom;
    @Column(name = "numero_telephone", nullable = false, length = 25) private String numeroTelephone;
    @Column(name = "numero_cin", nullable = false, length = 12, unique = true) private String numeroCin;
    @Column(name = "numero_etudiant", length = 40) private String numeroEtudiant;
    @Column(name = "filiere", length = 120) private String filiere;
    @Column(name = "promotion", length = 80) private String promotion;
    @Column(name = "annee_promotion", length = 9) private String anneePromotion;
    @Column(name = "signature_ref", length = 500) private String signatureRef;
    @Enumerated(EnumType.STRING) @Column(name = "type_signature", length = 30) private TypeSignature typeSignature;
    @Column(name = "date_inscription", nullable = false) private LocalDate dateInscription = LocalDate.now();
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private StatutMembre statut = StatutMembre.ACTIF;
}
