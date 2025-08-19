package isi.sn.gestlocimmeuble.repository;

import isi.sn.gestlocimmeuble.entity.Immeuble;
import isi.sn.gestlocimmeuble.entity.UniteLocation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UniteLocationRepository extends JpaRepository<UniteLocation, Long> {

    @Query(
            value = """
        select u.*
        from unite_location u
        join immeuble i on i.id = u.immeuble_id
        where u.statut = :statut
          and (:min    is null or u.loyer  >= :min)
          and (:max    is null or u.loyer  <= :max)
          and (:pieces is null or u.pieces = :pieces)
          and (:kw     is null or i.nom ilike concat('%', :kw, '%'))
      """,
            countQuery = """
        select count(*)
        from unite_location u
        join immeuble i on i.id = u.immeuble_id
        where u.statut = :statut
          and (:min    is null or u.loyer  >= :min)
          and (:max    is null or u.loyer  <= :max)
          and (:pieces is null or u.pieces = :pieces)
          and (:kw     is null or i.nom ilike concat('%', :kw, '%'))
      """,
            nativeQuery = true
    )
    Page<UniteLocation> searchDisponibles(
            @Param("statut") String statut,     // <- STRING !
            @Param("min") Double min,
            @Param("max") Double max,
            @Param("pieces") Integer pieces,
            @Param("kw") String kw,
            Pageable pageable
    );

    Page<UniteLocation> findByStatut(UniteLocation.Statut statut, Pageable pageable);
    List<UniteLocation> findByStatut(UniteLocation.Statut statut);
    Page<UniteLocation> findByImmeubleId(Long immeubleId, Pageable pageable);
}
