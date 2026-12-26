package tn.iit.stages.mapper;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import tn.iit.stages.dto.*;
import tn.iit.stages.entity.*;

@Component
public class SuiviMapper {
    public AvancementDto versDto(Avancement entite) {
        AvancementDto dto = new AvancementDto();
        dto.setId(entite.getId());
        dto.setDescription(entite.getDescription());
        dto.setDateDeclaration(entite.getDateDeclaration());
        return dto;
    }

    public List<AvancementDto> versListeAvancement(List<Avancement> entites) {
        List<AvancementDto> resultat = new ArrayList<>();
        for (Avancement entite : entites) resultat.add(versDto(entite));
        return resultat;
    }

    public LivrableDto versDto(Livrable entite) {
        LivrableDto dto = new LivrableDto();
        dto.setId(entite.getId());
        dto.setTitre(entite.getTitre());
        dto.setLien(entite.getLien());
        dto.setDescription(entite.getDescription());
        dto.setDateDepot(entite.getDateDepot());
        return dto;
    }

    public List<LivrableDto> versListeLivrable(List<Livrable> entites) {
        List<LivrableDto> resultat = new ArrayList<>();
        for (Livrable entite : entites) resultat.add(versDto(entite));
        return resultat;
    }

    public ReunionDto versDto(ReunionSuivi entite) {
        ReunionDto dto = new ReunionDto();
        dto.setId(entite.getId());
        dto.setDateReunion(entite.getDateReunion());
        dto.setSujet(entite.getSujet());
        dto.setCompteRendu(entite.getCompteRendu());
        return dto;
    }

    public List<ReunionDto> versListeReunion(List<ReunionSuivi> entites) {
        List<ReunionDto> resultat = new ArrayList<>();
        for (ReunionSuivi entite : entites) resultat.add(versDto(entite));
        return resultat;
    }

    public ObservationDto versDto(Observation entite) {
        ObservationDto dto = new ObservationDto();
        dto.setId(entite.getId());
        dto.setContenu(entite.getContenu());
        dto.setRecommandation(entite.getRecommandation());
        dto.setDateObservation(entite.getDateObservation());
        return dto;
    }

    public List<ObservationDto> versListeObservation(List<Observation> entites) {
        List<ObservationDto> resultat = new ArrayList<>();
        for (Observation entite : entites) resultat.add(versDto(entite));
        return resultat;
    }

    public EtapeDto versDto(EtapeStage entite) {
        EtapeDto dto = new EtapeDto();
        dto.setId(entite.getId());
        dto.setLibelle(entite.getLibelle());
        dto.setStatut(entite.getStatut());
        return dto;
    }

    public List<EtapeDto> versListeEtape(List<EtapeStage> entites) {
        List<EtapeDto> resultat = new ArrayList<>();
        for (EtapeStage entite : entites) resultat.add(versDto(entite));
        return resultat;
    }

}
