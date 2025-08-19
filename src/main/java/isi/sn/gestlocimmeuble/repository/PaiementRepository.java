package isi.sn.gestlocimmeuble.repository;

import isi.sn.gestlocimmeuble.entity.Paiement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    @Query("""
            select p from Paiement p
            where p.statut = 'EN_RETARD'
            """)
    List<Paiement> findAllEnRetard();

    @Query("""
            select p
            from Paiement p
            where p.datePaiement is null
              and p.dateEcheance < :today
            order by p.dateEcheance asc
            """)
    List<Paiement> findEnRetard(@Param("today") LocalDate today);

    List<Paiement> findByContratLocataireEmail(String email);

    Page<Paiement> findByContratLocataireId(Long locataireId, Pageable pageable);

    List<Paiement> findByContratIdOrderByDateEcheanceAsc(Long id);

    Page<Paiement> findByContratLocataireIdOrderByDateEcheanceDesc(Long locataireId, Pageable pageable);

    @Query("""
            select coalesce(sum(p.montant), 0)
            from Paiement p
            where p.datePaiement is not null
              and p.datePaiement >= :start
              and p.datePaiement <  :end
            """)
    Double sommePayeePeriode(@Param("start") LocalDate start,
                             @Param("end")   LocalDate end);

    @Query("""
            select count(p)
            from Paiement p
            where p.datePaiement is null
              and p.dateEcheance < :limit
            """)
    long countImpayesEchus(@Param("limit") LocalDate limit);

}
