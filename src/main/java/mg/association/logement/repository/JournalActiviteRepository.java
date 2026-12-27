package mg.association.logement.repository;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import mg.association.logement.entity.JournalActivite;
public interface JournalActiviteRepository extends JpaRepository<JournalActivite,Long> {
 List<JournalActivite> findAllByDateActionGreaterThanEqualOrderByDateActionDesc(Instant depuis);
}
