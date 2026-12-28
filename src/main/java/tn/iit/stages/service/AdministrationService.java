package tn.iit.stages.service;


import java.util.List;
import org.springframework.data.domain.Page;
import tn.iit.stages.dto.CompteDto;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Utilisateur;

public interface AdministrationService {
    List<Etudiant> etudiants();
    List<Enseignant> enseignants();
    List<Entreprise> entreprises();
    Page<Utilisateur> rechercherComptes(String type, String motCle, int page);
    CompteDto compte(String type, Long id);
    void enregistrerCompte(String type, CompteDto dto, boolean creation);
    void supprimerCompte(String type, Long id);
    Entreprise entreprise(Long id);
    void enregistrerEntreprise(Entreprise entreprise);
    void supprimerEntreprise(Long id);
}
