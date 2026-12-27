package mg.association.logement.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import mg.association.logement.entity.ConditionEligibilite;

public interface ConditionEligibiliteRepository extends JpaRepository<ConditionEligibilite, Long> {
    List<ConditionEligibilite> findAllByCampagneIdOrderByIdAsc(Long campagneId);
    void deleteAllByCampagneId(Long campagneId);
}
