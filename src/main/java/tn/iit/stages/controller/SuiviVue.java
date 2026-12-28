package tn.iit.stages.controller;


import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
import tn.iit.stages.dto.*;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.SuiviService;

@Component
public class SuiviVue {
    private final StageService stages;
    private final SuiviService suivi;

    public SuiviVue(StageService stages, SuiviService suivi) {
        this.stages = stages;
        this.suivi = suivi;
    }

    public String liste(String role, Model model) {
        model.addAttribute("role", role);
        model.addAttribute("stages", stages.mesStages());
        return "suivi/liste";
    }

    public String detail(String role, Long id, Model model) {
        model.addAttribute("role", role);
        model.addAttribute("stage", stages.consulter(id));
        model.addAttribute("etapes", suivi.etapes(id));
        model.addAttribute("avancements", suivi.avancements(id));
        model.addAttribute("livrables", suivi.livrables(id));
        model.addAttribute("reunions", suivi.reunions(id));
        model.addAttribute("observations", suivi.observations(id));
        if (!model.containsAttribute("avancementDto")) model.addAttribute("avancementDto", new AvancementDto());
        if (!model.containsAttribute("livrableDto")) model.addAttribute("livrableDto", new LivrableDto());
        if (!model.containsAttribute("observationDto")) model.addAttribute("observationDto", new ObservationDto());
        if (!model.containsAttribute("reunionDto")) model.addAttribute("reunionDto", new ReunionDto());
        return "suivi/detail";
    }
}
