package isi.sn.gestlocimmeuble.rapports.repository;

import isi.sn.gestlocimmeuble.entity.Contrat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface ContratReportRepository extends JpaRepository<Contrat, Long> {

    @Query("""
        select count(c)
        from Contrat c
        where c.dateDebut <= :end
          and c.dateFin   >= :start
          and (:immeubleId is null or c.unite.immeuble.id = :immeubleId)
          and (:proprietaireId is null or c.unite.immeuble.proprietaire.id = :proprietaireId)
    """)
    long countActiveContracts(@Param("start") LocalDate start,
                              @Param("end") LocalDate end,
                              @Param("immeubleId") Long immeubleId,
                              @Param("proprietaireId") Long proprietaireId);
}
