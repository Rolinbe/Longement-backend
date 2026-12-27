package mg.association.logement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import mg.association.logement.entity.Campagne;
import mg.association.logement.enums.StatutCampagne;

public interface CampagneRepository extends JpaRepository<Campagne, Long> {
    boolean existsByLibelleIgnoreCase(String libelle);
    boolean existsByLibelleIgnoreCaseAndIdNot(String libelle, Long id);
    boolean existsByStatut(StatutCampagne statut);
}
