package isi.sn.gestlocimmeuble.controller;

import isi.sn.gestlocimmeuble.entity.Locataire;
import isi.sn.gestlocimmeuble.service.LocataireService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@Controller
@RequiredArgsConstructor
@RequestMapping("/locataires")
public class LocataireController {
    private final LocataireService service;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("locataires", service.getAll());
        return "locataires/list";
    }

    // Back-office : suppression
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/locataires";
    }
}
