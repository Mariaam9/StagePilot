package tn.iit.stages.service;


import java.util.List;
import tn.iit.stages.dto.CompteDto;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Enseignant;

/** Gestion des comptes pédagogiques et des entreprises. */
public interface AdministrationService {
    List<Etudiant> etudiants();
    List<Enseignant> enseignants();
    List<Entreprise> entreprises();
    CompteDto compte(String type, String username);
    void enregistrerCompte(String type, CompteDto dto, boolean creation);
    void supprimerCompte(String type, String username);
    Entreprise entreprise(Long id);
    void enregistrerEntreprise(Entreprise entreprise);
    void supprimerEntreprise(Long id);
}
