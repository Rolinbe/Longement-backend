package mg.association.logement.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import mg.association.logement.entity.Membre;
import mg.association.logement.enums.StatutMembre;

public interface MembreRepository extends JpaRepository<Membre, Long> {
    boolean existsByNumeroCin(String numeroCin);
    boolean existsByNumeroCinAndIdNot(String numeroCin, Long id);
    boolean existsByNumeroEtudiant(String numeroEtudiant);
    boolean existsByNumeroEtudiantAndIdNot(String numeroEtudiant, Long id);
    List<Membre> findAllByOrderByNomAscPrenomAsc();
    List<Membre> findByStatutOrderByNomAscPrenomAsc(StatutMembre statut);
}
