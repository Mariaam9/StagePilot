package tn.iit.stages.service;


import java.util.Date;
import java.util.List;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import tn.iit.stages.dto.CompteDto;
import tn.iit.stages.entity.*;
import tn.iit.stages.mapper.CompteFactory;
import tn.iit.stages.repository.*;

@Service
@Transactional
public class InitialisationService {
    private final RoleRepository roles;
    private final UtilisateurRepository utilisateurs;
    private final EntrepriseRepository entreprises;
    private final StageRepository stages;
    private final EtapeStageRepository etapes;
    private final ReunionSuiviRepository reunions;
    private final ObservationRepository observations;
    private final CompteFactory factory;

    public InitialisationService(RoleRepository roles, UtilisateurRepository utilisateurs,
            EntrepriseRepository entreprises, StageRepository stages, EtapeStageRepository etapes,
            ReunionSuiviRepository reunions, ObservationRepository observations, CompteFactory factory) {
        this.roles = roles;
        this.utilisateurs = utilisateurs;
        this.entreprises = entreprises;
        this.stages = stages;
        this.etapes = etapes;
        this.reunions = reunions;
        this.observations = observations;
        this.factory = factory;
    }

    public void initialiser() {
        if (utilisateurs.count() > 0) return;
        Role admin = creerRole("ADMIN", "Administrateur pédagogique");
        Role enseignant = creerRole("ENSEIGNANT", "Enseignant encadrant");
        Role etudiant = creerRole("ETUDIANT", "Étudiant stagiaire");
        creerCompte(admin, "admin", "Admin", "Pédagogique", "Admin@2027");
        Enseignant e1 = (Enseignant) creerCompte(enseignant, "enseignant1", "Amine", "Mansour", "Prof@2027");
        Enseignant e2 = (Enseignant) creerCompte(enseignant, "enseignant2", "Sonia", "Ben Ali", "Prof@2027");
        Etudiant a = (Etudiant) creerCompte(etudiant, "etudiant1", "Lina", "Kacem", "Etud@2027");
        Etudiant b = (Etudiant) creerCompte(etudiant, "etudiant2", "Youssef", "Trabelsi", "Etud@2027");
        creerCompte(etudiant, "etudiant3", "Nour", "Salah", "Etud@2027");
        Entreprise x = creerEntreprise("Nova Informatique", "Sfax");
        Entreprise y = creerEntreprise("Tech Solutions", "Tunis");
        creerStage("Application de suivi des demandes", a, e1, x, StatutStage.EN_COURS);
        creerStage("Gestion d'un catalogue de produits", b, e2, y, StatutStage.PLANIFIE);
    }

    private Role creerRole(String nom, String description) {
        Role role = new Role();
        role.setRole(nom);
        role.setDescription(description);
        return roles.save(role);
    }

    private Utilisateur creerCompte(Role role, String username, String prenom, String nom, String password) {
        CompteDto dto = new CompteDto();
        dto.setUsername(username);
        dto.setNom(nom);
        dto.setPrenom(prenom);
        dto.setEmail(username + "@example.com");
        dto.setPassword(password);
        dto.setMatricule(username);
        dto.setFormation("Génie informatique");
        dto.setSpecialite("Génie logiciel");
        return utilisateurs.save(factory.creer(dto, role));
    }

    private Entreprise creerEntreprise(String nom, String ville) {
        Entreprise entreprise = new Entreprise();
        entreprise.setNom(nom);
        entreprise.setAdresse(ville);
        entreprise.setEmail("contact@example.com");
        return entreprises.save(entreprise);
    }

    private void creerStage(String sujet, Etudiant etudiant, Enseignant enseignant, Entreprise entreprise, StatutStage statut) {
        Stage stage = new Stage();
        stage.setSujet(sujet);
        stage.setEtudiant(etudiant);
        stage.setEnseignant(enseignant);
        stage.setEntreprise(entreprise);
        stage.setDateDebut(java.sql.Date.valueOf("2027-02-01"));
        stage.setDateFin(java.sql.Date.valueOf("2027-06-30"));
        stage.setStatut(statut);
        stage = stages.save(stage);
        for (String libelle : List.of("Cadrage du sujet", "Réalisation", "Finalisation")) {
            EtapeStage etape = new EtapeStage();
            etape.setLibelle(libelle);
            etape.setStage(stage);
            etapes.save(etape);
        }
        creerSuivi(stage);
    }

    private void creerSuivi(Stage stage) {
        ReunionSuivi reunion = new ReunionSuivi();
        reunion.setDateReunion(java.sql.Date.valueOf("2027-02-10"));
        reunion.setSujet("Réunion de lancement");
        reunion.setCompteRendu("Présentation des objectifs et des livrables.");
        reunion.setStage(stage);
        reunions.save(reunion);
        Observation observation = new Observation();
        observation.setDateObservation(new Date());
        observation.setContenu("Le sujet est défini.");
        observation.setRecommandation("Préparer la conception avant le développement.");
        observation.setStage(stage);
        observations.save(observation);
    }
}
