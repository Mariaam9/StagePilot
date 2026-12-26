package tn.iit.stages.rest;


import java.util.Map;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.config.UtilisateurCourant;
import tn.iit.stages.repository.UtilisateurRepository;

@RestController
@RequestMapping("/api")
public class SessionRestController {
    private final UtilisateurCourant courant;

    private final UtilisateurRepository utilisateurs;

    public SessionRestController(UtilisateurCourant courant, UtilisateurRepository utilisateurs) {
        this.courant = courant;
        this.utilisateurs = utilisateurs;
    }

    @GetMapping("/session")
    public Map<String, String> session() {
        String role = courant.aRole("ROLE_ADMIN") ? "admin"
                : courant.aRole("ROLE_ENSEIGNANT") ? "enseignant" : "etudiant";
        String username = courant.username();
        String nom = utilisateurs.findById(username)
                .map(u -> u.getPrenom() + " " + u.getNom())
                .orElse(username);
        return Map.of("username", username, "role", role, "nom", nom);
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("header", token.getHeaderName(), "token", token.getToken());
    }
}
