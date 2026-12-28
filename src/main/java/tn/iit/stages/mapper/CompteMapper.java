package tn.iit.stages.mapper;


import org.springframework.stereotype.Component;
import tn.iit.stages.dto.CompteDto;
import tn.iit.stages.entity.*;

@Component
public class CompteMapper {
    public CompteDto versDto(Utilisateur utilisateur) {
        CompteDto dto = new CompteDto();
        dto.setId(utilisateur.getId());
        dto.setNom(utilisateur.getNom());
        dto.setPrenom(utilisateur.getPrenom());
        dto.setEmail(utilisateur.getEmail());
        if (utilisateur instanceof Etudiant) {
            dto.setFormation(((Etudiant) utilisateur).getFormation());
        }
        if (utilisateur instanceof Enseignant) {
            dto.setSpecialite(((Enseignant) utilisateur).getSpecialite());
        }
        return dto;
    }
}
