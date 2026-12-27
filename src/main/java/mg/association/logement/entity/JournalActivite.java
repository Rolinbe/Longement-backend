package mg.association.logement.entity;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter @Setter @NoArgsConstructor
@Entity @Table(name="journal_activites")
public class JournalActivite {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="email_responsable",nullable=false,length=320) private String emailResponsable;
 @Column(name="nom_responsable",length=160) private String nomResponsable;
 @Column(name="prenom_membre",length=100) private String prenomMembre;
 @Column(nullable=false,length=10) private String methode;
 @Column(nullable=false,length=500) private String ressource;
 @Column(name="date_action",nullable=false) private Instant dateAction=Instant.now();
}
