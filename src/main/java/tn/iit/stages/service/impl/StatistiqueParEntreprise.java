package tn.iit.stages.service.impl;


import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.StrategieStatistique;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.repository.EntrepriseRepository;

@Component
public class StatistiqueParEntreprise implements StrategieStatistique {
    private final StageRepository stages;
    private final EntrepriseRepository elements;

    public StatistiqueParEntreprise(StageRepository stages, EntrepriseRepository elements) {
        this.stages = stages;
        this.elements = elements;
    }

    public String type() { return "ENTREPRISE"; }

    public Map<String, Long> calculer() {
        Map<String, Long> resultat = new LinkedHashMap<>();
        for (Entreprise e : elements.findAll()) {
            resultat.put(e.getNom() + " (#" + e.getId() + ")", stages.compterParEntreprise(e));
        }
        return resultat;
    }
}
