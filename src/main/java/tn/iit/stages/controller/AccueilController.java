package tn.iit.stages.controller;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import tn.iit.stages.config.UtilisateurCourant;

@Controller
public class AccueilController {
    private final UtilisateurCourant courant;

    public AccueilController(UtilisateurCourant courant) {
        this.courant = courant;
    }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/")
    public String accueil() {
        if (courant.aRole("ROLE_ADMIN")) return "redirect:/admin";
        if (courant.aRole("ROLE_ENSEIGNANT")) return "redirect:/csr/";
        if (courant.aRole("ROLE_ETUDIANT")) return "redirect:/csr/";
        return "redirect:/login";
    }
}
