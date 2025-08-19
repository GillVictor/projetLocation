package isi.sn.gestlocimmeuble.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/")
    String home() { return "redirect:/offres"; }
    @GetMapping("/login")
    public String login(){ return "login"; }
}
