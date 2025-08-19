package isi.sn.gestlocimmeuble.controller;

import isi.sn.gestlocimmeuble.repository.PaiementRepository;
import isi.sn.gestlocimmeuble.service.LocataireService;
import isi.sn.gestlocimmeuble.service.PaiementService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequiredArgsConstructor
public class MesPaiementsController {

    private final PaiementRepository repo;
    private final LocataireService locataireService;
    private final PaiementService paiementService;

    @GetMapping("/mes-paiements")
    @PreAuthorize("hasRole('LOCATAIRE')")
    public String mesPaiements(@RequestParam(defaultValue="0") int page,
                               @RequestParam(defaultValue="12") int size,
                               Model model) {
        var me = locataireService.getCurrent();
        var data = repo.findByContratLocataireIdOrderByDateEcheanceDesc(me.getId(),
                PageRequest.of(page, size, Sort.by("dateEcheance").descending())
                );
        model.addAttribute("data", data);
        return "locataires/paiements";
    }

    @GetMapping("/mes-paiements/{id}/recu.pdf")
    @PreAuthorize("hasRole('LOCATAIRE')")
    public ResponseEntity<byte[]> recuMoi(@PathVariable Long id) {
        var me = locataireService.getCurrent();
        var p = repo.findById(id).orElseThrow();

        if (!p.getContrat().getLocataire().getId().equals(me.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (p.getDatePaiement() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Paiement non enregistré.");
        }

        byte[] pdf = paiementService.genererRecu(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=recu-"+id+".pdf")
                .body(pdf);
    }
}
