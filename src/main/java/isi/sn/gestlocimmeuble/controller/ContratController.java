// src/main/java/isi/sn/gestlocimmeuble/controller/ContratController.java
package isi.sn.gestlocimmeuble.controller;

import isi.sn.gestlocimmeuble.service.ContratService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class ContratController {

    private final ContratService contratService;

    @GetMapping("/mes-contrats")
    @PreAuthorize("hasRole('LOCATAIRE')")
    public String myContracts(@RequestParam(defaultValue="0") int page,
                              @RequestParam(defaultValue="10") int size,
                              Model model){
        var data = contratService.mesContrats(PageRequest.of(page, size));
        model.addAttribute("data", data);
        return "locataires/contrats";
    }
}

