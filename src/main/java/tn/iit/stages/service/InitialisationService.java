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
    private final UtilisateurRepository utilisateurs;
    private final EntrepriseRepository entreprises;
    private final StageRepository stages;
    private final EtapeStageRepository etapes;
    private final ReunionSuiviRepository reunions;
    private final ObservationRepository observations;
    private final CompteFactory factory;

    public InitialisationService(UtilisateurRepository utilisateurs,
            EntrepriseRepository entreprises, StageRepository stages, EtapeStageRepository etapes,
            ReunionSuiviRepository reunions, ObservationRepository observations, CompteFactory factory) {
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
        Role admin = Role.ADMIN;
        Role enseignant = Role.ENSEIGNANT;
        Role etudiant = Role.ETUDIANT;
        creerCompte(admin, "admin.pedagogique", "Admin", "Pédagogique", "test.2027");
        Enseignant e1 = (Enseignant) creerCompte(enseignant, "amine.mansour", "Amine", "Mansour", "test.2027");
        Enseignant e2 = (Enseignant) creerCompte(enseignant, "sonia.benali", "Sonia", "Ben Ali", "test.2027");
        Etudiant a = (Etudiant) creerCompte(etudiant, "lina.kacem", "Lina", "Kacem", "test.2027");
        Etudiant b = (Etudiant) creerCompte(etudiant, "youssef.trabelsi", "Youssef", "Trabelsi", "test.2027");
        creerCompte(etudiant, "nour.salah", "Nour", "Salah", "test.2027");
        Entreprise x = creerEntreprise("Nova Informatique", "Sfax");
        Entreprise y = creerEntreprise("Tech Solutions", "Tunis");
        creerStage("Application de suivi des demandes", a, e1, x, StatutStage.EN_COURS);
        creerStage("Gestion d'un catalogue de produits", b, e2, y, StatutStage.PLANIFIE);
    }

    private Utilisateur creerCompte(Role role, String prefixeEmail, String prenom, String nom, String password) {
        CompteDto dto = new CompteDto();
        dto.setNom(nom);
        dto.setPrenom(prenom);
        dto.setEmail(prefixeEmail + "@gmail.com");
        dto.setPassword(password);
        dto.setFormation("Génie informatique");
        dto.setSpecialite("Génie logiciel");
        return utilisateurs.save(factory.creer(dto, role));
    }

    private Entreprise creerEntreprise(String nom, String ville) {
        Entreprise entreprise = new Entreprise();
        entreprise.setNom(nom);
        entreprise.setAdresse(ville);
        entreprise.setEmail("contact.entreprise@gmail.com");
        return entreprises.save(entreprise);
    }

    private void creerStage(String sujet, Etudiant etudiant, Enseignant enseignant, Entreprise entreprise, StatutStage statut) {
        Stage stage = new Stage();
        stage.setSujet(sujet);
        stage.setEtudiant(etudiant);
        stage.setEnseignant(enseignant);
        stage.setEntreprise(entreprise);
        java.time.LocalDate debut = statut == StatutStage.EN_COURS
                ? java.time.LocalDate.now().minusDays(15) : java.time.LocalDate.now().plusDays(35);
        stage.setDateDebut(java.sql.Date.valueOf(debut));
        stage.setDateFin(java.sql.Date.valueOf(debut.plusMonths(5)));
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
        reunion.setDateReunion(java.sql.Date.valueOf(Stage.dateCivile(stage.getDateDebut()).plusDays(9)));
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
