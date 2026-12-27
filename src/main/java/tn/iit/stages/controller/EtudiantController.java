package tn.iit.stages.controller;


import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.dto.*;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.service.SuiviService;

@Controller
@RequestMapping("/etudiant")
public class EtudiantController {
    private static final String ROLE = "etudiant";
    private final SuiviService suivi;
    private final SuiviVue vue;

    public EtudiantController(SuiviService suivi, SuiviVue vue) {
        this.suivi = suivi;
        this.vue = vue;
    }

    @GetMapping
    public String accueil(Model model) { return vue.liste(ROLE, model); }

    @GetMapping("/stages/{id}")
    public String detail(@PathVariable Long id, Model model) { return vue.detail(ROLE, id, model); }

    @PostMapping("/stages/{id}/avancements")
    public String declarer(@PathVariable Long id, @Valid AvancementDto avancementDto,
            BindingResult resultat, Model model) {
        if (resultat.hasErrors()) return detail(id, model);
        try {
            suivi.declarerAvancement(id, avancementDto);
        } catch (RegleMetierException e) {
            model.addAttribute("erreur", e.getMessage());
            return detail(id, model);
        }
        return "redirect:/etudiant/stages/" + id;
    }

    @PostMapping("/stages/{id}/livrables")
    public String deposer(@PathVariable Long id, @Valid LivrableDto livrableDto,
            BindingResult resultat, Model model) {
        if (resultat.hasErrors()) return detail(id, model);
        try {
            suivi.deposerLivrable(id, livrableDto);
        } catch (RegleMetierException e) {
            model.addAttribute("erreur", e.getMessage());
            return detail(id, model);
        }
        return "redirect:/etudiant/stages/" + id;
    }
}
