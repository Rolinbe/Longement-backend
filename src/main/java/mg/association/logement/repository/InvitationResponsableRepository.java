package mg.association.logement.repository;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import mg.association.logement.entity.InvitationResponsable;

public interface InvitationResponsableRepository extends JpaRepository<InvitationResponsable, Long> {
    Optional<InvitationResponsable> findByTokenHash(String hash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from InvitationResponsable i where i.tokenHash = :hash")
    Optional<InvitationResponsable> findByTokenHashForUpdate(@Param("hash") String hash);
}
