package mg.association.logement.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import mg.association.logement.entity.Attribution;
import mg.association.logement.enums.StatutAttribution;

public interface AttributionRepository extends JpaRepository<Attribution, Long> {
    @Query("""
        select count(a) from Attribution a
        where a.chambre.id = :chambreId
          and a.statut = :statut
          and a.campagne.statut = mg.association.logement.enums.StatutCampagne.EN_COURS
        """)
    long compterPlacesOccupees(@Param("chambreId") Long chambreId, @Param("statut") StatutAttribution statut);

    @Query("""
        select count(a) from Attribution a
        where a.chambre.id = :chambreId
          and a.numeroPorte = :numeroPorte
          and a.statut = :statut
          and a.campagne.statut = mg.association.logement.enums.StatutCampagne.EN_COURS
        """)
    long compterPlacesOccupeesParPorte(@Param("chambreId") Long chambreId, @Param("numeroPorte") String numeroPorte, @Param("statut") StatutAttribution statut);

    @Query("""
        select count(a) from Attribution a
        where a.chambre.id = :chambreId
          and a.numeroPorte = :numeroPorte
          and a.statut = :statut
          and a.campagne.statut = mg.association.logement.enums.StatutCampagne.EN_COURS
          and a.id <> :attributionId
        """)
    long compterPlacesOccupeesParPorteSansAttribution(@Param("chambreId") Long chambreId, @Param("numeroPorte") String numeroPorte, @Param("statut") StatutAttribution statut, @Param("attributionId") Long attributionId);

    List<Attribution> findAllByMembreIdAndStatut(Long membreId, StatutAttribution statut);
    List<Attribution> findAll();
    boolean existsByMembreIdAndCampagneId(Long membreId, Long campagneId);
    boolean existsByMembreIdAndCampagneIdAndIdNot(Long membreId, Long campagneId, Long id);
    boolean existsByMembreIdAndCampagneIdAndStatutAndIdNot(Long membreId, Long campagneId, StatutAttribution statut, Long id);
    List<Attribution> findAllByOrderByDateAttributionDescIdDesc();
}
