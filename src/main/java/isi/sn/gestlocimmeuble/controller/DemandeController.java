// src/main/java/isi/sn/gestlocimmeuble/controller/DemandeController.java
package isi.sn.gestlocimmeuble.controller;

import isi.sn.gestlocimmeuble.service.DemandeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class DemandeController {
    private final DemandeService service;

    // Création d'une demande (protégé LOCATAIRE par SecurityConfig; PreAuthorize = ceinture+bretelles)
    @PostMapping("/demandes")
    @PreAuthorize("hasRole('LOCATAIRE')")
    public String create(@RequestParam Long uniteId,
                         @RequestParam(required = false) String message,
                         RedirectAttributes ra) {
        try {
            service.envoyer(uniteId, message);
            ra.addFlashAttribute("ok", "Demande bien envoyée.");
            return "redirect:/mes-demandes";
        } catch (Exception e) {
            ra.addFlashAttribute("err", e.getMessage());
            return "redirect:/offres/"; // revient sur la fiche de l’unité
        }
    }

    // Liste "Mes demandes"
    @GetMapping("/mes-demandes")
    @PreAuthorize("hasRole('LOCATAIRE')")
    public String myList(@RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         Model model) {
        var data = service.mesDemandes(PageRequest.of(page, size));
        model.addAttribute("data", data);
        return "locataires/demandes";
    }
}
