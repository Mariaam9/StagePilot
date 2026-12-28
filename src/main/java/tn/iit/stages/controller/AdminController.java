package tn.iit.stages.controller;


import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.dto.*;
import tn.iit.stages.entity.*;
import tn.iit.stages.exception.*;
import tn.iit.stages.mapper.StageMapper;
import tn.iit.stages.service.AdministrationService;
import tn.iit.stages.service.StageService;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AdministrationService administration;
    private final StageService stages;
    private final StageMapper mapper;

    public AdminController(AdministrationService administration, StageService stages, StageMapper mapper) {
        this.administration = administration;
        this.stages = stages;
        this.mapper = mapper;
    }

    @GetMapping
    public String tableauDeBord(Model model) {
        model.addAttribute("role", "admin");
        model.addAttribute("parStatut", stages.statistiquesParStatut());
        model.addAttribute("parEntreprise", stages.statistiquesParEntreprise());
        model.addAttribute("parEnseignant", stages.statistiquesParEnseignant());
        model.addAttribute("sansStage", stages.etudiantsSansStage());
        model.addAttribute("sansEncadrant", stages.etudiantsSansEncadrant());
        return "admin/tableau";
    }

    @GetMapping("/comptes/{type}")
    public String comptes(@PathVariable String type, @RequestParam(defaultValue = "") String mc,
            @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("role", "admin");
        model.addAttribute("type", type);
        if (!"etudiants".equals(type) && !"enseignants".equals(type)) {
            return erreur(model, "Type de compte inconnu.");
        }
        model.addAttribute("mc", mc.strip());
        model.addAttribute("pageComptes", administration.rechercherComptes(type, mc, page));
        return "admin/comptes";
    }

    @GetMapping("/comptes/{type}/nouveau")
    public String nouveauCompte(@PathVariable String type, Model model) {
        model.addAttribute("compteDto", new CompteDto());
        return formulaireCompte(type, true, model);
    }

    @GetMapping("/comptes/{type}/{id}/modifier")
    public String modifierCompte(@PathVariable String type, @PathVariable Long id, Model model) {
        model.addAttribute("compteDto", administration.compte(type, id));
        return formulaireCompte(type, false, model);
    }

    @PostMapping("/comptes/{type}/enregistrer")
    public String enregistrerCompte(@PathVariable String type, @RequestParam boolean creation,
            @Valid CompteDto compteDto, BindingResult resultat, Model model) {
        if (resultat.hasErrors()) return formulaireCompte(type, creation, model);
        try {
            administration.enregistrerCompte(type, compteDto, creation);
        } catch (RegleMetierException | EntiteIntrouvableException e) {
            model.addAttribute("erreur", e.getMessage());
            return formulaireCompte(type, creation, model);
        }
        return "redirect:/admin/comptes/" + type;
    }

    @PostMapping("/comptes/{type}/{id}/supprimer")
    public String supprimerCompte(@PathVariable String type, @PathVariable Long id,
            @RequestParam(defaultValue = "") String mc, @RequestParam(defaultValue = "0") int page,
            Model model, RedirectAttributes redirect) {
        try {
            administration.supprimerCompte(type, id);
        } catch (RegleMetierException | EntiteIntrouvableException e) {
            model.addAttribute("erreur", e.getMessage());
            return comptes(type, mc, page, model);
        }
        if (!mc.isBlank()) redirect.addAttribute("mc", mc);
        if (page > 0) redirect.addAttribute("page", page);
        return "redirect:/admin/comptes/" + type;
    }

    private String formulaireCompte(String type, boolean creation, Model model) {
        model.addAttribute("role", "admin");
        model.addAttribute("type", type);
        model.addAttribute("creation", creation);
        return "admin/compte-form";
    }

    @GetMapping("/entreprises")
    public String entreprises(Model model) {
        model.addAttribute("role", "admin");
        model.addAttribute("entreprises", administration.entreprises());
        return "admin/entreprises";
    }

    @GetMapping("/entreprises/nouvelle")
    public String nouvelleEntreprise(Model model) {
        model.addAttribute("entreprise", new Entreprise());
        model.addAttribute("role", "admin");
        return "admin/entreprise-form";
    }

    @GetMapping("/entreprises/{id}/modifier")
    public String modifierEntreprise(@PathVariable Long id, Model model) {
        model.addAttribute("entreprise", administration.entreprise(id));
        model.addAttribute("role", "admin");
        return "admin/entreprise-form";
    }

    @PostMapping("/entreprises/enregistrer")
    public String enregistrerEntreprise(@Valid Entreprise entreprise, BindingResult resultat, Model model) {
        model.addAttribute("role", "admin");
        if (resultat.hasErrors()) return "admin/entreprise-form";
        try {
            administration.enregistrerEntreprise(entreprise);
        } catch (RegleMetierException | EntiteIntrouvableException e) {
            model.addAttribute("erreur", e.getMessage());
            return "admin/entreprise-form";
        }
        return "redirect:/admin/entreprises";
    }

    @PostMapping("/entreprises/{id}/supprimer")
    public String supprimerEntreprise(@PathVariable Long id, Model model) {
        try {
            administration.supprimerEntreprise(id);
        } catch (RegleMetierException | EntiteIntrouvableException e) {
            model.addAttribute("erreur", e.getMessage());
            return entreprises(model);
        }
        return "redirect:/admin/entreprises";
    }

    @GetMapping("/stages")
    public String listeStages(@RequestParam(defaultValue = "") String mc,
            @RequestParam(required = false) StatutStage statut,
            @RequestParam(required = false) Long etudiantId,
            @RequestParam(required = false) Long enseignantId,
            @RequestParam(required = false) Long entrepriseId,
            @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("role", "admin");
        model.addAttribute("mc", mc.strip());
        model.addAttribute("statut", statut);
        model.addAttribute("etudiantId", etudiantId);
        model.addAttribute("enseignantId", enseignantId);
        model.addAttribute("entrepriseId", entrepriseId);
        model.addAttribute("statuts", StatutStage.values());
        model.addAttribute("etudiants", administration.etudiants());
        model.addAttribute("enseignants", administration.enseignants());
        model.addAttribute("entreprises", administration.entreprises());
        model.addAttribute("pageStages", stages.rechercher(mc, statut, etudiantId,
                enseignantId, entrepriseId, page));
        return "admin/stages";
    }

    @GetMapping("/stages/nouveau")
    public String nouveauStage(Model model) {
        model.addAttribute("stageDto", new StageDto());
        return formulaireStage(model);
    }

    @GetMapping("/stages/{id}/modifier")
    public String modifierStage(@PathVariable Long id, Model model) {
        model.addAttribute("stageDto", mapper.versFormulaire(stages.consulter(id)));
        return formulaireStage(model);
    }

    @PostMapping("/stages/enregistrer")
    public String enregistrerStage(@Valid StageDto stageDto, BindingResult resultat, Model model) {
        if (resultat.hasErrors()) return formulaireStage(model);
        try {
            stages.enregistrer(stageDto);
        } catch (RegleMetierException | AffectationInvalideException | EntiteIntrouvableException | StageIntrouvableException e) {
            model.addAttribute("erreur", e.getMessage());
            return formulaireStage(model);
        }
        return "redirect:/admin/stages";
    }

    @PostMapping("/stages/{id}/statut")
    public String changerStatut(@PathVariable Long id, @RequestParam StatutStage statut, Model model) {
        try {
            stages.changerStatut(id, statut);
        } catch (RegleMetierException | StageIntrouvableException e) {
            return erreur(model, e.getMessage());
        }
        return "redirect:/admin/stages";
    }

    private String formulaireStage(Model model) {
        model.addAttribute("role", "admin");
        model.addAttribute("etudiants", administration.etudiants());
        model.addAttribute("enseignants", administration.enseignants());
        model.addAttribute("entreprises", administration.entreprises());
        return "admin/stage-form";
    }

    private String erreur(Model model, String message) {
        model.addAttribute("role", "admin");
        model.addAttribute("erreur", message);
        return "erreur";
    }
}
