package isi.sn.gestlocimmeuble.controller;

import isi.sn.gestlocimmeuble.repository.LocataireRepository;
import isi.sn.gestlocimmeuble.service.ContratService;
import isi.sn.gestlocimmeuble.service.UniteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/contrats")
@PreAuthorize("hasAnyRole('ADMIN','PROPRIETAIRE')")
public class ContratAdminController {
    private final ContratService contratService;
    private final UniteService uniteService;
    private final LocataireRepository locataireRepo;

    @GetMapping
    public String list(@RequestParam(defaultValue="0") int page,
                       @RequestParam(defaultValue="10") int size,
                       Model model) {
        var data = contratService.lister(PageRequest.of(page, size)); // ou getAll()
        model.addAttribute("data", data);
        return "contrats/list";
    }

    @GetMapping("/new")
    public String form(Model model){
        model.addAttribute("unites", uniteService.listDisponiblesAll());
        model.addAttribute("locataires", locataireRepo.findAll());
        return "contrats/new"; // ou "contrats/form" selon ta vue
    }

    @PostMapping
    public String create(@RequestParam Long locataireId,
                         @RequestParam Long uniteId,
                         @RequestParam String dateDebut,
                         @RequestParam(required=false) String dateFin,
                         @RequestParam Double loyer) {
        var debut = LocalDate.parse(dateDebut);
        var fin = (dateFin == null || dateFin.isBlank()) ? null : LocalDate.parse(dateFin);
        contratService.creerContrat(locataireId, uniteId, debut, fin, loyer);
        return "redirect:/admin/contrats";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id){
        contratService.delete(id);
        return "redirect:/admin/contrats";
    }
}

