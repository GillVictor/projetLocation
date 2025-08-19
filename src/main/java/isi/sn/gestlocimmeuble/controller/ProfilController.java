package isi.sn.gestlocimmeuble.controller;

import isi.sn.gestlocimmeuble.service.LocataireService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller @RequiredArgsConstructor
public class ProfilController {
    private final LocataireService locataireService;

    @GetMapping("/profil")
    @PreAuthorize("isAuthenticated()")
    public String profil(Model model){
        var me = locataireService.getCurrent();
        model.addAttribute("me", me);
        return "locataires/profil";
    }
}
