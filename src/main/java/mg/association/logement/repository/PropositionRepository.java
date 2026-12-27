package mg.association.logement.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import mg.association.logement.entity.Proposition;
import mg.association.logement.enums.StatutProposition;

public interface PropositionRepository extends JpaRepository<Proposition, Long> {
    List<Proposition> findAllByStatutOrderByDateCreationAsc(StatutProposition statut);

    List<Proposition> findAllByCampagneIdOrderByDateCreationDesc(Long campagneId);

    boolean existsByMembreIdAndCampagneIdAndStatut(
        Long membreId, Long campagneId, StatutProposition statut
    );

    boolean existsByMembreIdAndCampagneIdAndStatutIn(
        Long membreId, Long campagneId, List<StatutProposition> statuts
    );

    long countByChambreIdAndCampagneIdAndStatut(
        Long chambreId, Long campagneId, StatutProposition statut
    );

    boolean existsByChambreIdAndCampagneIdAndStatut(
        Long chambreId, Long campagneId, StatutProposition statut
    );
}
