package isi.sn.gestlocimmeuble.controller;

import isi.sn.gestlocimmeuble.service.LocataireService;
import isi.sn.gestlocimmeuble.entity.LocataireRegister;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/locataires")
public class LocataireAuthController {

    private final LocataireService service;

    @GetMapping("/register")
    public String showRegister(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new LocataireRegister());
        }
        return "locataires/register";
    }

    @PostMapping("/register")
    public String doRegister(@Valid @ModelAttribute("form") LocataireRegister form,
                             BindingResult br,
                             RedirectAttributes ra) {
        if (br.hasErrors()) return "locataires/register";
        try {
            service.register(form.getNom(), form.getEmail(), form.getUsername(), form.getPassword());
        } catch (IllegalArgumentException e) {
            br.rejectValue("email", "duplicate", e.getMessage()); // ex. "Email déjà utilisé"
            return "locataires/register";
        }
        ra.addFlashAttribute("ok", "Compte créé. Vous pouvez vous connecter.");
        return "redirect:/login";
    }
}
