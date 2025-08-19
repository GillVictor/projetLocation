package isi.sn.gestlocimmeuble.controller;

import isi.sn.gestlocimmeuble.repository.ImmeubleRepository;
import isi.sn.gestlocimmeuble.repository.UniteLocationRepository;
import isi.sn.gestlocimmeuble.service.LocataireService;
import org.springframework.data.domain.PageRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
@RequestMapping("/offres")
public class OffreController {
    private final LocataireService service;
    private final ImmeubleRepository imRepo;              // <-- ajout
    private final UniteLocationRepository uniteRepo;

    @GetMapping
    public String list(@RequestParam(required=false) Double min,
                       @RequestParam(required=false) Double max,
                       @RequestParam(required=false) Integer pieces,
                       @RequestParam(required=false, name="kw") String kw,
                       @RequestParam(defaultValue="0") int page,
                       @RequestParam(defaultValue="8") int size,
                       Model model) {
        var data = service.search(min, max, pieces, kw, PageRequest.of(page, size));
        model.addAttribute("data", data);
        model.addAttribute("min", min);
        model.addAttribute("max", max);
        model.addAttribute("pieces", pieces);
        model.addAttribute("kw", kw);
        return "offres/list";
    }

    @GetMapping("/{immeubleId}")
    public String detail(@PathVariable Long immeubleId, Model model) {
        var immeuble = imRepo.findById(immeubleId).orElseThrow();
        // on charge les unités via le repo d'unités (évite LazyInitializationException)
        var unites = uniteRepo.findByImmeubleId(immeubleId, PageRequest.of(0, 1000)).getContent();

        model.addAttribute("immeuble", immeuble);
        model.addAttribute("unites", unites);
        return "offres/detail";
    }
}

