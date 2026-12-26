package tn.iit.stages.service;


import java.util.List;
import tn.iit.stages.dto.*;
import tn.iit.stages.entity.*;

/** Suivi des stages par les étudiants et leurs encadrants. */
public interface SuiviService {
    List<EtapeStage> etapes(Long stageId);
    List<Avancement> avancements(Long stageId);
    List<Livrable> livrables(Long stageId);
    List<ReunionSuivi> reunions(Long stageId);
    List<Observation> observations(Long stageId);
    Avancement declarerAvancement(Long stageId, AvancementDto dto);
    Livrable deposerLivrable(Long stageId, LivrableDto dto);
    ReunionSuivi enregistrerReunion(Long stageId, ReunionDto dto);
    void supprimerReunion(Long stageId, Long reunionId);
    Observation ajouterObservation(Long stageId, ObservationDto dto);
    void validerEtape(Long stageId, Long etapeId, StatutEtape statut);
}
