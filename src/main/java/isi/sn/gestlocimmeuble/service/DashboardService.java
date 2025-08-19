package isi.sn.gestlocimmeuble.service;

import isi.sn.gestlocimmeuble.entity.DemandeLocation;
import isi.sn.gestlocimmeuble.entity.Utilisateur;
import isi.sn.gestlocimmeuble.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class DashboardService {

    private final ImmeubleRepository immeubleRepo;
    private final UniteLocationRepository uniteRepo;
    private final ContratRepository contratRepo;
    private final PaiementRepository paiementRepo;
    private final UtilisateurRepository utilisateurRepo;
    private final DemandeLocationRepository demandeLocationRepo;

    public Stats stats(LocalDate start, LocalDate end) {
        LocalDate today = LocalDate.now();

        LocalDate startBound = (start != null) ? start : LocalDate.of(1, 1, 1);
        LocalDate endBound   = (end   != null) ? end   : LocalDate.of(9999, 12, 31);

        long nbImmeubles = immeubleRepo.count();
        long nbUnites    = uniteRepo.count();
        long contratsActifs = contratRepo.countActifs(today);

        long unitesOccupees    = contratsActifs;
        long unitesDisponibles = Math.max(0, nbUnites - unitesOccupees);

        double revenus = Optional.ofNullable(
                paiementRepo.sommePayeePeriode(startBound, endBound)
        ).orElse(0.0);

        long impayesEchus = paiementRepo.countImpayesEchus(today);

        long nbAdmins        = utilisateurRepo.countByRole(Utilisateur.Role.ADMIN);
        long nbProprietaires = utilisateurRepo.countByRole(Utilisateur.Role.PROPRIETAIRE);
        long nbLocataires    = utilisateurRepo.countByRole(Utilisateur.Role.LOCATAIRE);

        long demandesEnAttente = demandeLocationRepo.countByStatut(DemandeLocation.Statut.EN_ATTENTE);

        return new Stats(
                nbImmeubles, nbUnites, unitesOccupees, unitesDisponibles,
                contratsActifs, revenus, impayesEchus, demandesEnAttente,
                nbAdmins, nbProprietaires, nbLocataires, start, end
        );
    }

    public record Stats(
            long nbImmeubles,
            long nbUnites,
            long unitesOccupees,
            long unitesDisponibles,
            long contratsActifs,
            double revenusPeriode,
            long loyersImpayesEchus,
            long demandesEnAttente,
            long nbAdmins,
            long nbProprietaires,
            long nbLocataires,
            LocalDate start,
            LocalDate end
    ) {}
}
