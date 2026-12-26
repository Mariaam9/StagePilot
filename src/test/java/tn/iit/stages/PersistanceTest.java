package tn.iit.stages;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.*;
import tn.iit.stages.repository.*;

@SpringBootTest
@Transactional
class PersistanceTest {
    @Autowired StageRepository stages;
    @Autowired EtudiantRepository etudiants;
    @Autowired EnseignantRepository enseignants;
    @Autowired EntrepriseRepository entreprises;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired RoleRepository roles;
    @Autowired ReunionSuiviRepository reunions;
    @Autowired ObservationRepository observations;
    @Autowired EtapeStageRepository etapes;
    @Autowired AvancementRepository avancements;
    @Autowired LivrableRepository livrables;

    @Test
    void heritageEtRoles() {
        assertEquals(3, etudiants.count());
        assertEquals(2, enseignants.count());
        assertEquals(6, utilisateurs.count());
        assertEquals(3, roles.count());
        assertInstanceOf(Etudiant.class, utilisateurs.findById("etudiant1").orElseThrow());
        assertEquals("ETUDIANT", etudiants.findById("etudiant1").orElseThrow().getRoles().iterator().next().getRole());
    }

    @Test
    void rechercheStageEtAffectation() {
        Etudiant etudiant = etudiants.findById("etudiant1").orElseThrow();
        Enseignant enseignant = enseignants.findById("enseignant1").orElseThrow();
        assertEquals(1, stages.findByEtudiant(etudiant).size());
        assertEquals(1, stages.findByEnseignant(enseignant).size());
        assertEquals(1, stages.chercherStagesActifs(etudiant, StatutStage.PLANIFIE, StatutStage.EN_COURS).size());
        assertEquals(1, stages.findBySujetLike("%catalogue%", org.springframework.data.domain.PageRequest.of(0, 6)).getTotalElements());
    }

    @Test
    void statistiques() {
        assertEquals(1, stages.compterParStatut(StatutStage.EN_COURS));
        assertEquals(1, stages.compterParStatut(StatutStage.PLANIFIE));
        assertEquals(1, stages.compterEtudiantsSansStage());
        assertEquals(0, stages.compterEtudiantsSansEncadrant(StatutStage.PLANIFIE, StatutStage.EN_COURS));
        for (Entreprise entreprise : entreprises.findAll()) assertEquals(1, stages.compterParEntreprise(entreprise));
        for (Enseignant enseignant : enseignants.findAll()) assertEquals(1, stages.compterParEnseignant(enseignant));
    }

    @Test
    void relationsDeSuivi() {
        Stage stage = stages.findByEtudiant(etudiants.findById("etudiant1").orElseThrow()).get(0);
        assertEquals(3, etapes.findByStage(stage).size());
        assertEquals(1, reunions.findByStage(stage).size());
        assertEquals(1, observations.findByStage(stage).size());
        Avancement avancement = new Avancement();
        avancement.setDateDeclaration(new java.util.Date());
        avancement.setDescription("Conception réalisée.");
        avancement.setStage(stage);
        avancements.saveAndFlush(avancement);
        assertEquals(1, avancements.findByStage(stage).size());
        Livrable livrable = new Livrable();
        livrable.setTitre("Rapport");
        livrable.setDescription("Document de conception");
        livrable.setDateDepot(new java.util.Date());
        livrable.setStage(stage);
        livrables.saveAndFlush(livrable);
        assertEquals(1, livrables.findByStage(stage).size());
    }
}
