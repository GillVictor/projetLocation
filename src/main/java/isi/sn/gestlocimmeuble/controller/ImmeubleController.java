package isi.sn.gestlocimmeuble.controller;

import isi.sn.gestlocimmeuble.entity.Immeuble;
import isi.sn.gestlocimmeuble.repository.ImmeubleRepository;
import isi.sn.gestlocimmeuble.repository.UtilisateurRepository;
import isi.sn.gestlocimmeuble.service.ImmeubleService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import isi.sn.gestlocimmeuble.repository.UtilisateurRepository;

@Controller
@RequestMapping("/immeubles") @RequiredArgsConstructor
public class ImmeubleController {
    private final ImmeubleService service;
    private final ImmeubleRepository repo;
    private final UtilisateurRepository userRepo;

    @GetMapping
    public String list(@RequestParam(defaultValue="") String kw,
                       @RequestParam(defaultValue="0") int page,
                       @RequestParam(defaultValue="8") int size,
                       Model model){
        Page<Immeuble> data = service.list(kw, PageRequest.of(page, size, Sort.by("id").ascending()));
        model.addAttribute("data", data);
        model.addAttribute("kw", kw);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        return "immeubles/list";
    }

    @GetMapping("/new")
    public String form(Model model){
        model.addAttribute("immeuble", new Immeuble());
        return "immeubles/form";
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth != null && auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role::equals);
    }

    @PostMapping
    public String save(@Valid Immeuble i, BindingResult br, Authentication auth){
        if(br.hasErrors()) return "immeubles/form";
        if (i.getProprietaire() == null && hasRole(auth, "ROLE_PROPRIETAIRE")) {
            i.setProprietaire(userRepo.findByUsername(auth.getName()).orElseThrow());
        }
        service.save(i);
        return "redirect:/immeubles";
    }

    @GetMapping("/{id}")
    public String show(@PathVariable Long id, Model model){
        Immeuble i = service.getById(id);
        model.addAttribute("immeuble", i);
        return "immeubles/show";
    }


    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model){
        model.addAttribute("immeuble", service.getById(id));
        return "immeubles/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid Immeuble i, BindingResult br, Authentication auth){
        if(br.hasErrors()) return "immeubles/form";
        Immeuble existing = service.getById(id);
        if (i.getProprietaire() == null) {
            i.setProprietaire(existing.getProprietaire());
        }
        i.setId(id);
        service.save(i);
        return "redirect:/immeubles";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id){
        service.delete(id);
        return "redirect:/immeubles";
    }
}
