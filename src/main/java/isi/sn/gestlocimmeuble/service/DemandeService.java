// src/main/java/isi/sn/gestlocimmeuble/service/DemandeService.java
package isi.sn.gestlocimmeuble.service;

import isi.sn.gestlocimmeuble.entity.DemandeLocation;
import isi.sn.gestlocimmeuble.entity.UniteLocation;
import isi.sn.gestlocimmeuble.repository.DemandeLocationRepository;
import isi.sn.gestlocimmeuble.repository.UniteLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DemandeService {
    private final DemandeLocationRepository repo;
    private final UniteLocationRepository uniteRepo;
    private final LocataireService locataireService;

    public DemandeLocation envoyer(Long uniteId, String message) {
        var locataire = locataireService.getCurrent();
        var unite = uniteRepo.findById(uniteId).orElseThrow();

        if (unite.getStatut() != UniteLocation.Statut.DISPONIBLE) {
            throw new IllegalStateException("Cette unité n'est pas disponible.");
        }

        // Évite doublons si EN_ATTENTE ou déjà acceptée
        var block = List.of(DemandeLocation.Statut.EN_ATTENTE, DemandeLocation.Statut.ACCEPTEE);
        if (repo.existsByLocataireIdAndUniteIdAndStatutIn(locataire.getId(), uniteId, block)) {
            throw new IllegalArgumentException("Vous avez déjà une demande en cours ou acceptée pour cette unité.");
        }

        var d = DemandeLocation.builder()
                .locataire(locataire)
                .unite(unite)
                .dateCreation(LocalDateTime.now())
                .statut(DemandeLocation.Statut.EN_ATTENTE)
                .message(message)
                .build();
        return repo.save(d);
    }

    public Page<DemandeLocation> mesDemandes(Pageable pageable) {
        var locataire = locataireService.getCurrent();
        return repo.findByLocataireIdOrderByDateCreationDesc(locataire.getId(), pageable);
    }
}
