package tn.iit.stages.mapper;


import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import tn.iit.stages.dto.*;
import tn.iit.stages.entity.*;

@Component
public class StageMapper {
    public StageDto versFormulaire(Stage stage) {
        StageDto dto = new StageDto();
        dto.setId(stage.getId());
        dto.setSujet(stage.getSujet());
        dto.setDateDebut(stage.getDateDebut());
        dto.setDateFin(stage.getDateFin());
        dto.setUsernameEtudiant(stage.getEtudiant().getUsername());
        dto.setUsernameEnseignant(stage.getEnseignant() == null ? null : stage.getEnseignant().getUsername());
        dto.setEntrepriseId(stage.getEntreprise().getId());
        return dto;
    }

    public StageVueDto versVue(Stage stage) {
        StageVueDto dto = new StageVueDto();
        dto.setId(stage.getId());
        dto.setSujet(stage.getSujet());
        dto.setDateDebut(stage.getDateDebut());
        dto.setDateFin(stage.getDateFin());
        dto.setStatut(stage.getStatut());
        dto.setEtudiant(stage.getEtudiant().getPrenom() + " " + stage.getEtudiant().getNom());
        dto.setEnseignant(stage.getEnseignant() == null ? "Non affecté"
                : stage.getEnseignant().getPrenom() + " " + stage.getEnseignant().getNom());
        dto.setEntreprise(stage.getEntreprise().getNom());
        return dto;
    }

    public List<StageVueDto> versListe(List<Stage> stages) {
        List<StageVueDto> resultat = new ArrayList<>();
        for (Stage stage : stages) resultat.add(versVue(stage));
        return resultat;
    }
}
