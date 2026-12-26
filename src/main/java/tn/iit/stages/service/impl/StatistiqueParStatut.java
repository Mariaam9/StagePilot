package tn.iit.stages.service.impl;


import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.StrategieStatistique;
import tn.iit.stages.entity.StatutStage;

@Component
public class StatistiqueParStatut implements StrategieStatistique {
    private final StageRepository stages;

    public StatistiqueParStatut(StageRepository stages) {
        this.stages = stages;
    }

    public String type() { return "STATUT"; }

    public Map<String, Long> calculer() {
        Map<String, Long> resultat = new LinkedHashMap<>();
        for (StatutStage statut : StatutStage.values()) {
            resultat.put(statut.name(), stages.compterParStatut(statut));
        }
        return resultat;
    }
}
