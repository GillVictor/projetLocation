// src/main/java/isi/sn/gestlocimmeuble/service/ContratService.java
package isi.sn.gestlocimmeuble.service;

import isi.sn.gestlocimmeuble.entity.Contrat;
import isi.sn.gestlocimmeuble.entity.Paiement;
import isi.sn.gestlocimmeuble.entity.UniteLocation;
import isi.sn.gestlocimmeuble.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service @RequiredArgsConstructor
public class ContratService {
    private final ContratRepository contratRepo;
    private final PaiementRepository paiementRepo;
    private final UniteLocationRepository uniteRepo;
    private final LocataireRepository locataireRepo;
    private final LocataireService locataireService;

    @Transactional
    public Contrat creerContrat(Long locataireId, Long uniteId,
                                LocalDate dateDebut, LocalDate dateFin,
                                Double montantMensuel) {

        var locataire = locataireRepo.findById(locataireId).orElseThrow();
        var unite     = uniteRepo.findById(uniteId).orElseThrow();

        if (unite.getStatut() != UniteLocation.Statut.DISPONIBLE) {
            throw new IllegalStateException("L’unité n’est pas disponible.");
        }

        var c = Contrat.builder()
                .locataire(locataire)
                .unite(unite)
                .dateDebut(dateDebut)
                .dateFin(dateFin)
                .montantMensuel(montantMensuel)
                .build();

        c = contratRepo.save(c);

        LocalDate start = dateDebut.withDayOfMonth(1);
        LocalDate end   = (dateFin != null ? dateFin : dateDebut.plusYears(1)).withDayOfMonth(1);

        for (LocalDate m = start; !m.isAfter(end); m = m.plusMonths(1)) {
            paiementRepo.save(Paiement.builder()
                    .contrat(c)
                    .dateEcheance(m)
                    .montant(montantMensuel)
                    .build());
        }

        return c;
    }

    public Page<Contrat> mesContrats(Pageable pageable) {
        var locataire = locataireService.getCurrent();
        return contratRepo.findByLocataireIdOrderByDateDebutDesc(locataire.getId(), pageable);
    }

    public List<Contrat> getAll() { return contratRepo.findAll(); }

    @Transactional
    public void delete(Long id) { contratRepo.deleteById(id); }

    public Page<Contrat> lister(Pageable pageable) {
        return contratRepo.findAll(pageable); // JpaRepository l'a déjà
    }
}
