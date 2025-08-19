package isi.sn.gestlocimmeuble.rapports.repository;

import isi.sn.gestlocimmeuble.entity.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PaiementReportRepository extends JpaRepository<Paiement, Long> {

    @Query("""
        select coalesce(sum(p.montant), 0.0)
        from Paiement p
        where p.datePaiement between :start and :end
          and (:immeubleId is null or p.contrat.unite.immeuble.id = :immeubleId)
          and (:proprietaireId is null or p.contrat.unite.immeuble.proprietaire.id = :proprietaireId)
    """)
    Double revenueSum(@Param("start") LocalDate start,
                      @Param("end") LocalDate end,
                      @Param("immeubleId") Long immeubleId,
                      @Param("proprietaireId") Long proprietaireId);

    @Query("""
        select function('year', p.datePaiement) as y,
               function('month', p.datePaiement) as m,
               coalesce(sum(p.montant), 0.0)
        from Paiement p
        where p.datePaiement between :start and :end
          and (:immeubleId is null or p.contrat.unite.immeuble.id = :immeubleId)
          and (:proprietaireId is null or p.contrat.unite.immeuble.proprietaire.id = :proprietaireId)
        group by function('year', p.datePaiement), function('month', p.datePaiement)
        order by function('year', p.datePaiement), function('month', p.datePaiement)
    """)
    List<Object[]> revenueByMonth(@Param("start") LocalDate start,
                                  @Param("end") LocalDate end,
                                  @Param("immeubleId") Long immeubleId,
                                  @Param("proprietaireId") Long proprietaireId);

    @Query("""
        select new isi.sn.gestlocimmeuble.rapports.dto.UnpaidRow(
            c.id,
            c.locataire.nom,
            coalesce(sum(case when p.dateEcheance between :start and :end then p.montant else 0.0 end), 0.0),
            coalesce(sum(case when p.dateEcheance between :start and :end and p.datePaiement is not null then p.montant else 0.0 end), 0.0),
            coalesce(sum(case when p.dateEcheance between :start and :end then p.montant else 0.0 end), 0.0)
              - coalesce(sum(case when p.dateEcheance between :start and :end and p.datePaiement is not null then p.montant else 0.0 end), 0.0),
            sum(case when p.dateEcheance between :start and :end and p.datePaiement is null then 1 else 0 end)
        )
        from Paiement p join p.contrat c
        where p.dateEcheance between :start and :end
          and (:immeubleId is null or c.unite.immeuble.id = :immeubleId)
          and (:proprietaireId is null or c.unite.immeuble.proprietaire.id = :proprietaireId)
        group by c.id, c.locataire.nom
        having (
            coalesce(sum(case when p.dateEcheance between :start and :end then p.montant else 0.0 end), 0.0)
          - coalesce(sum(case when p.dateEcheance between :start and :end and p.datePaiement is not null then p.montant else 0.0 end), 0.0)
        ) > 0.0
        order by c.id asc
    """)
    List<isi.sn.gestlocimmeuble.rapports.dto.UnpaidRow> unpaidByContract(@Param("start") LocalDate start,
                                                                         @Param("end") LocalDate end,
                                                                         @Param("immeubleId") Long immeubleId,
                                                                         @Param("proprietaireId") Long proprietaireId);
}
