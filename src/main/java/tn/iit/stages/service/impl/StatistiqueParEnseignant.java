package tn.iit.stages.service.impl;


import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.StrategieStatistique;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.repository.EnseignantRepository;

@Component
public class StatistiqueParEnseignant implements StrategieStatistique {
    private final StageRepository stages;
    private final EnseignantRepository elements;

    public StatistiqueParEnseignant(StageRepository stages, EnseignantRepository elements) {
        this.stages = stages;
        this.elements = elements;
    }

    public String type() { return "ENSEIGNANT"; }

    public Map<String, Long> calculer() {
        Map<String, Long> resultat = new LinkedHashMap<>();
        for (Enseignant e : elements.findAll()) {
            resultat.put(e.getPrenom() + " " + e.getNom() + " (" + e.getUsername() + ")", stages.compterParEnseignant(e));
        }
        return resultat;
    }
}
