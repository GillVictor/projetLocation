package isi.sn.gestlocimmeuble.controller;

import isi.sn.gestlocimmeuble.repository.ContratRepository;
import isi.sn.gestlocimmeuble.repository.PaiementRepository;
import isi.sn.gestlocimmeuble.repository.UtilisateurRepository;
import isi.sn.gestlocimmeuble.service.PaiementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller @RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','PROPRIETAIRE')")
public class PaiementController {
    private final PaiementRepository paiementRepo;
    private final ContratRepository contratRepo;
    private final PaiementService paiementService;
    private final UtilisateurRepository userRepo;

    @GetMapping("/contrats/{id}/paiements")
    public String listeContrat(@PathVariable Long id, Model model) {
        var contrat = contratRepo.findById(id).orElseThrow();
        var paiements = paiementRepo.findByContratIdOrderByDateEcheanceAsc(id);
        model.addAttribute("contrat", contrat);
        model.addAttribute("paiements", paiements);
        return "paiement/list";
    }


    @GetMapping("/paiements")
    public String all(@RequestParam(required = false) Long contratId,
                      Model model,
                      Authentication auth) {
        if (contratId != null) {
            return "redirect:/contrats/" + contratId + "/paiements";
        }

        boolean isAdmin = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);

        var contrats = isAdmin
                ? contratRepo.findAllByOrderByDateDebutDesc()
                : contratRepo.findByUniteImmeubleProprietaireIdOrderByDateDebutDesc(
                userRepo.findByUsername(auth.getName()).orElseThrow().getId()
        );

        System.out.println("[/paiements] user=" + auth.getName()
                + " isAdmin=" + isAdmin + " contrats=" + contrats.size());

        model.addAttribute("contrats", contrats);
        return "paiement/select-contrat";
    }



    @PostMapping("/paiements/{id}/payer")
    public String payer(@PathVariable Long id) {
        paiementService.marquerPaye(id);
        var contratId = paiementRepo.findById(id).orElseThrow().getContrat().getId();
        return "redirect:/contrats/" + contratId + "/paiements?ok=Paiement+enregistré";
    }

    @GetMapping(value="/paiements/{id}/recu.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @ResponseBody
    public byte[] recu(@PathVariable Long id) {
        return paiementService.genererRecu(id);
    }
}
