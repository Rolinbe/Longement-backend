package mg.association.logement.entity;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name = "responsables_autorises")
public class ResponsableAutorise {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 320) private String email;
    @Column(name = "nom_affiche", length = 200) private String nomAffiche;
    @Column(name = "date_creation", nullable = false) private Instant dateCreation = Instant.now();
    @Column(nullable = false) private boolean actif = true;
}
