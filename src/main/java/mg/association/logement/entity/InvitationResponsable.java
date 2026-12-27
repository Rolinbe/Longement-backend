package mg.association.logement.entity;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name = "invitations_responsables")
public class InvitationResponsable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "token_hash", nullable = false, unique = true, length = 64) private String tokenHash;
    @Column(name = "cree_par", nullable = false, length = 320) private String creePar;
    @Column(name = "date_creation", nullable = false) private Instant dateCreation;
    @Column(name = "date_expiration", nullable = false) private Instant dateExpiration;
    @Column(name = "date_utilisation") private Instant dateUtilisation;
    @Column(name = "utilise_par", length = 320) private String utilisePar;
}
