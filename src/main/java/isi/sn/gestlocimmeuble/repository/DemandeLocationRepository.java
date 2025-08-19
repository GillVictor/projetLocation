package isi.sn.gestlocimmeuble.repository;

import isi.sn.gestlocimmeuble.entity.DemandeLocation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface DemandeLocationRepository extends JpaRepository<DemandeLocation, Long> {
    Page<DemandeLocation> findByLocataireIdOrderByDateCreationDesc(Long locataireId, Pageable pageable);

    boolean existsByLocataireIdAndUniteIdAndStatutIn(
            Long locataireId,
            Long uniteId,
            Collection<DemandeLocation.Statut> statuts
    );

    long countByStatut(DemandeLocation.Statut statut);
}