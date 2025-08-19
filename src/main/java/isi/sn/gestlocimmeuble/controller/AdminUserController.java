// src/main/java/isi/sn/gestlocimmeuble/controller/AdminUserController.java
package isi.sn.gestlocimmeuble.controller;

import isi.sn.gestlocimmeuble.entity.Utilisateur;
import isi.sn.gestlocimmeuble.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UtilisateurRepository userRepo;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("admins",        userRepo.findByRole(Utilisateur.Role.ADMIN));
        model.addAttribute("proprietaires", userRepo.findByRole(Utilisateur.Role.PROPRIETAIRE));
        model.addAttribute("locataires",    userRepo.findByRole(Utilisateur.Role.LOCATAIRE));
        return "admin/users";
    }
}
