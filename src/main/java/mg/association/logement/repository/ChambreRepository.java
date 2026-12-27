package mg.association.logement.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import mg.association.logement.entity.Chambre;

public interface ChambreRepository extends JpaRepository<Chambre, Long> {
    List<Chambre> findAllByOrderByLogementNomAscNumeroAsc();
    List<Chambre> findAllByLogementIdOrderByNumeroAsc(Long logementId);
    long countByLogementId(Long logementId);
    boolean existsByLogementIdAndTypeChambre(Long logementId, mg.association.logement.enums.TypeChambre typeChambre);
    boolean existsByLogementIdAndTypeChambreAndIdNot(Long logementId, mg.association.logement.enums.TypeChambre typeChambre, Long id);
}
