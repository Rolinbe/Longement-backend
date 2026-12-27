package mg.association.logement.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import mg.association.logement.entity.ResponsableAutorise;

public interface ResponsableAutoriseRepository extends JpaRepository<ResponsableAutorise, Long> {
    Optional<ResponsableAutorise> findByEmailIgnoreCaseAndActifTrue(String email);
    Optional<ResponsableAutorise> findByEmailIgnoreCase(String email);
}
