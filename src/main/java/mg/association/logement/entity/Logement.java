package mg.association.logement.entity;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mg.association.logement.enums.StatutLogement;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name = "logements")
public class Logement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 120) private String nom;
    @Column(nullable = false, length = 255) private String adresse;
    @Column(length = 1000) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private StatutLogement statut = StatutLogement.ACTIF;
    @OneToMany(mappedBy = "logement", fetch = FetchType.LAZY)
    private List<Chambre> chambres = new ArrayList<>();
}
