package tn.iit.stages.controller;


import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.dto.*;
import tn.iit.stages.entity.*;
import tn.iit.stages.exception.*;
import tn.iit.stages.mapper.SuiviMapper;
import tn.iit.stages.service.SuiviService;

@Controller
@RequestMapping("/enseignant")
public class EnseignantController {
    private static final String ROLE = "enseignant";
    private final SuiviService suivi;
    private final SuiviVue vue;
    private final SuiviMapper mapper;

    public EnseignantController(SuiviService suivi, SuiviVue vue, SuiviMapper mapper) {
        this.suivi = suivi;
        this.vue = vue;
        this.mapper = mapper;
    }

    @GetMapping
    public String accueil(Model model) { return vue.liste(ROLE, model); }

    @GetMapping("/stages/{id}")
    public String detail(@PathVariable Long id, Model model) { return vue.detail(ROLE, id, model); }

    @PostMapping("/stages/{id}/reunions")
    public String enregistrerReunion(@PathVariable Long id, @Valid ReunionDto reunionDto,
            BindingResult resultat, Model model) {
        if (resultat.hasErrors()) return detail(id, model);
        try {
            suivi.enregistrerReunion(id, reunionDto);
        } catch (RegleMetierException | EntiteIntrouvableException e) {
            return erreur(id, model, e.getMessage());
        }
        return redirection(id);
    }

    @GetMapping("/stages/{id}/reunions/{reunionId}/modifier")
    public String modifierReunion(@PathVariable Long id, @PathVariable Long reunionId, Model model) {
        for (ReunionSuivi reunion : suivi.reunions(id)) {
            if (reunion.getId().equals(reunionId)) {
                model.addAttribute("reunionDto", mapper.versDto(reunion));
                return detail(id, model);
            }
        }
        return erreur(id, model, "Réunion introuvable.");
    }

    @PostMapping("/stages/{id}/reunions/{reunionId}/supprimer")
    public String supprimerReunion(@PathVariable Long id, @PathVariable Long reunionId, Model model) {
        try {
            suivi.supprimerReunion(id, reunionId);
        } catch (RegleMetierException | EntiteIntrouvableException e) {
            return erreur(id, model, e.getMessage());
        }
        return redirection(id);
    }

    @PostMapping("/stages/{id}/observations")
    public String ajouterObservation(@PathVariable Long id, @Valid ObservationDto observationDto,
            BindingResult resultat, Model model) {
        if (resultat.hasErrors()) return detail(id, model);
        try {
            suivi.ajouterObservation(id, observationDto);
        } catch (RegleMetierException e) {
            return erreur(id, model, e.getMessage());
        }
        return redirection(id);
    }

    @PostMapping("/stages/{id}/etapes/{etapeId}")
    public String valider(@PathVariable Long id, @PathVariable Long etapeId,
            @RequestParam StatutEtape statut, Model model) {
        try {
            suivi.validerEtape(id, etapeId, statut);
        } catch (RegleMetierException | EntiteIntrouvableException e) {
            return erreur(id, model, e.getMessage());
        }
        return redirection(id);
    }

    private String erreur(Long id, Model model, String message) {
        model.addAttribute("erreur", message);
        return detail(id, model);
    }

    private String redirection(Long id) { return "redirect:/enseignant/stages/" + id; }
}
