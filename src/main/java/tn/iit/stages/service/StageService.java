package tn.iit.stages.service;


import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import tn.iit.stages.dto.StageDto;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;

public interface StageService {
    Page<Stage> rechercher(String motCle, int page);
    Page<Stage> rechercher(String motCle, StatutStage statut, Long etudiantId,
                            Long enseignantId, Long entrepriseId, int page);
    List<Stage> mesStages();
    Stage consulter(Long id);
    Stage enregistrer(StageDto dto);
    Stage affecter(Long id, Long enseignantId);
    void changerStatut(Long id, StatutStage statut);
    Map<String, Long> statistiquesParStatut();
    Map<String, Long> statistiquesParEntreprise();
    Map<String, Long> statistiquesParEnseignant();
    long etudiantsSansStage();
    long etudiantsSansEncadrant();
}
