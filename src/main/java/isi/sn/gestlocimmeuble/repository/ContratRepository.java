package isi.sn.gestlocimmeuble.repository;

import isi.sn.gestlocimmeuble.entity.Contrat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ContratRepository extends JpaRepository<Contrat, Long> {
    Page<Contrat> findByLocataireIdOrderByDateDebutDesc(Long locataireId, Pageable pageable);

    List<Contrat> findByUniteImmeubleProprietaireUsernameOrderByDateDebutDesc(String username);

    @Query("""
           select count(c) from Contrat c
           where c.dateDebut <= :today
             and (c.dateFin is null or c.dateFin >= :today)
           """)
    long countActifs(@Param("today") LocalDate today);

    List<Contrat> findAllByOrderByDateDebutDesc();

    List<Contrat> findByUniteImmeubleProprietaireIdOrderByDateDebutDesc(Long proprietaireId);
}