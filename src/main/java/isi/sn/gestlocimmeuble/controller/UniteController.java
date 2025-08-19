package isi.sn.gestlocimmeuble.controller;

import isi.sn.gestlocimmeuble.entity.Immeuble;
import isi.sn.gestlocimmeuble.entity.UniteLocation;
import isi.sn.gestlocimmeuble.service.ImmeubleService;
import isi.sn.gestlocimmeuble.service.UniteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/unites")
@RequiredArgsConstructor
public class UniteController {

    private final UniteService uniteService;
    private final ImmeubleService immeubleService;

    // Liste des unités d’un immeuble
    @GetMapping
    public String listByImmeuble(@RequestParam Long immeubleId,
                                 @RequestParam(defaultValue = "0") int page,
                                 Model model) {
        Immeuble immeuble = immeubleService.getById(immeubleId);
        Page<UniteLocation> unites = uniteService.listByImmeuble(immeubleId, PageRequest.of(page, 5));

        model.addAttribute("unites", unites);
        model.addAttribute("immeuble", immeuble);
        return "unites/list";
    }

    // Formulaire création
    @GetMapping("/new")
    public String form(@RequestParam Long immeubleId, Model model) {
        Immeuble immeuble = immeubleService.getById(immeubleId);

        UniteLocation unite = new UniteLocation();
        unite.setImmeuble(immeuble); // Pré-remplissage

        model.addAttribute("unite", unite);
        model.addAttribute("immeuble", immeuble);
        return "unites/form";
    }

    @GetMapping("/all")
    public String listAll(@RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "5") int size,
                          Model model) {
        Page<UniteLocation> unites = uniteService.listAll(PageRequest.of(page, size));
        model.addAttribute("unites", unites);
        return "unites/list-all"; // nouveau template adapté
    }

    // Sauvegarde
    @PostMapping
    public String save(@Valid @ModelAttribute UniteLocation unite, BindingResult br, Model model) {
        if (br.hasErrors()) {
            model.addAttribute("immeuble", unite.getImmeuble());
            return "unites/form";
        }
        uniteService.save(unite.getImmeuble().getId(), unite);
        return "redirect:/unites?immeubleId=" + unite.getImmeuble().getId();
    }

    // Suppression
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        var u = uniteService.getById(id);
        Long immeubleId = u.getImmeuble().getId();
        uniteService.delete(id);
        return "redirect:/unites?immeubleId=" + immeubleId;
    }

    // Édition : afficher le formulaire pré-rempli
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        UniteLocation unite = uniteService.getById(id);
        Immeuble immeuble = unite.getImmeuble();
        model.addAttribute("unite", unite);
        model.addAttribute("immeuble", immeuble);
        return "unites/form"; // on réutilise le même template
    }

    // Édition : soumettre la mise à jour
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("unite") UniteLocation unite,
                         BindingResult br, Model model) {
        if (br.hasErrors()) {
            model.addAttribute("immeuble", unite.getImmeuble());
            return "unites/form";
        }
        unite.setId(id); // important pour que save() fasse un update
        uniteService.save(unite.getImmeuble().getId(), unite); // save() = create/update
        return "redirect:/unites?immeubleId=" + unite.getImmeuble().getId();
    }

}
