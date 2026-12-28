package tn.iit.stages.service.impl;


import java.util.Date;
import java.util.List;
import jakarta.transaction.Transactional;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Service;
import tn.iit.stages.dto.*;
import tn.iit.stages.entity.*;
import tn.iit.stages.exception.*;
import tn.iit.stages.repository.*;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.SuiviService;

@Service
@Transactional
public class SuiviServiceImpl implements SuiviService {
    private final StageService stages;
    private final EtapeStageRepository etapes;
    private final AvancementRepository avancements;
    private final LivrableRepository livrables;
    private final ReunionSuiviRepository reunions;
    private final ObservationRepository observations;

    public SuiviServiceImpl(StageService stages, EtapeStageRepository etapes,
            AvancementRepository avancements, LivrableRepository livrables,
            ReunionSuiviRepository reunions, ObservationRepository observations) {
        this.stages = stages;
        this.etapes = etapes;
        this.avancements = avancements;
        this.livrables = livrables;
        this.reunions = reunions;
        this.observations = observations;
    }

    public List<EtapeStage> etapes(Long id) { return etapes.findByStage(stages.consulter(id)); }
    public List<Avancement> avancements(Long id) { return avancements.findByStage(stages.consulter(id)); }
    public List<Livrable> livrables(Long id) { return livrables.findByStage(stages.consulter(id)); }
    public List<ReunionSuivi> reunions(Long id) { return reunions.findByStage(stages.consulter(id)); }
    public List<Observation> observations(Long id) { return observations.findByStage(stages.consulter(id)); }

    @Secured("ROLE_ETUDIANT")
    public Avancement declarerAvancement(Long id, AvancementDto dto) {
        Stage stage = stageActif(id);
        obligatoire(dto.getDescription(), "Description");
        Avancement avancement = new Avancement();
        avancement.setDescription(dto.getDescription());
        avancement.setDateDeclaration(new Date());
        avancement.setStage(stage);
        return avancements.save(avancement);
    }

    @Secured("ROLE_ETUDIANT")
    public Livrable deposerLivrable(Long id, LivrableDto dto) {
        Stage stage = stageActif(id);
        obligatoire(dto.getTitre(), "Titre");
        if (vide(dto.getLien()) && vide(dto.getDescription())) {
            throw new RegleMetierException("Renseignez un lien ou une description.");
        }
        Livrable livrable = new Livrable();
        livrable.setTitre(dto.getTitre());
        livrable.setLien(dto.getLien());
        livrable.setDescription(dto.getDescription());
        livrable.setDateDepot(new Date());
        livrable.setStage(stage);
        return livrables.save(livrable);
    }

    @Secured("ROLE_ENSEIGNANT")
    public ReunionSuivi enregistrerReunion(Long id, ReunionDto dto) {
        Stage stage = stagePourReunions(id);
        obligatoire(dto.getSujet(), "Sujet");
        if (dto.getDateReunion() == null) throw new RegleMetierException("Date de réunion obligatoire.");
        ReunionSuivi reunion = dto.getId() == null ? new ReunionSuivi() : chercherReunion(id, dto.getId());
        reunion.setDateReunion(dto.getDateReunion());
        reunion.setSujet(dto.getSujet());
        reunion.setCompteRendu(dto.getCompteRendu());
        reunion.setStage(stage);
        return reunions.save(reunion);
    }

    @Secured("ROLE_ENSEIGNANT")
    public void supprimerReunion(Long id, Long reunionId) {
        stagePourReunions(id);
        reunions.delete(chercherReunion(id, reunionId));
    }

    @Secured("ROLE_ENSEIGNANT")
    public Observation ajouterObservation(Long id, ObservationDto dto) {
        Stage stage = stageActif(id);
        obligatoire(dto.getContenu(), "Observation");
        Observation observation = new Observation();
        observation.setContenu(dto.getContenu());
        observation.setRecommandation(dto.getRecommandation());
        observation.setDateObservation(new Date());
        observation.setStage(stage);
        return observations.save(observation);
    }

    @Secured("ROLE_ENSEIGNANT")
    public void validerEtape(Long id, Long etapeId, StatutEtape statut) {
        Stage stage = stageActif(id);
        EtapeStage etape = etapes.findById(etapeId).orElseThrow(
                () -> new EntiteIntrouvableException("Étape introuvable."));
        if (!etape.getStage().getId().equals(stage.getId())) throw new EntiteIntrouvableException("Étape introuvable.");
        if (!transitionValide(etape.getStatut(), statut)) {
            throw new RegleMetierException("Transition d'étape non autorisée.");
        }
        etape.setStatut(statut);
        etapes.save(etape);
    }

    private boolean transitionValide(StatutEtape actuel, StatutEtape suivant) {
        return (actuel == StatutEtape.A_VALIDER && (suivant == StatutEtape.VALIDEE || suivant == StatutEtape.REFUSEE))
                || (actuel == StatutEtape.REFUSEE && suivant == StatutEtape.VALIDEE);
    }

    private Stage stageActif(Long id) {
        Stage stage = stages.consulter(id);
        if (!stage.getStatut().permetSuivi()) throw new RegleMetierException("Le suivi est réservé aux stages en cours.");
        return stage;
    }

    private Stage stagePourReunions(Long id) {
        Stage stage = stages.consulter(id);
        if (!stage.getStatut().permetReunions()) throw new RegleMetierException("Le stage doit être approuvé ou en cours.");
        return stage;
    }

    private ReunionSuivi chercherReunion(Long stageId, Long reunionId) {
        ReunionSuivi reunion = reunions.findById(reunionId).orElseThrow(
                () -> new EntiteIntrouvableException("Réunion introuvable."));
        if (!reunion.getStage().getId().equals(stageId)) throw new EntiteIntrouvableException("Réunion introuvable.");
        return reunion;
    }

    private void obligatoire(String valeur, String champ) {
        if (vide(valeur)) throw new RegleMetierException(champ + " obligatoire.");
    }

    private boolean vide(String valeur) {
        return valeur == null || valeur.isBlank();
    }
}
