package tn.iit.stages.rest;


import java.util.Map;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.config.UtilisateurCourant;
import tn.iit.stages.entity.Utilisateur;
import org.springframework.security.access.AccessDeniedException;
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
    public Map<String, Object> session() {
        String role = courant.aRole("ROLE_ADMIN") ? "admin"
                : courant.aRole("ROLE_ENSEIGNANT") ? "enseignant" : "etudiant";
        Utilisateur compte = utilisateurs.findById(courant.id())
                .orElseThrow(() -> new AccessDeniedException("Compte introuvable."));
        return Map.of("id", compte.getId(), "email", compte.getEmail(), "role", role,
                "nom", compte.getPrenom() + " " + compte.getNom());
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("header", token.getHeaderName(), "token", token.getToken());
    }
}
