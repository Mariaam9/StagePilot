package tn.iit.stages;

import static org.junit.jupiter.api.Assertions.*;
import java.sql.Date;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.*;
import tn.iit.stages.repository.*;
import tn.iit.stages.service.AdministrationService;
import tn.iit.stages.service.StageService;

@SpringBootTest
@Transactional
class RecherchePaginationTest {
    @Autowired AdministrationService administration;
    @Autowired StageService service;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired EtudiantRepository etudiants;
    @Autowired EnseignantRepository enseignants;
    @Autowired StageRepository stages;

    @BeforeEach
    void connecter() {
        Long id = utilisateurs.findByEmailIgnoreCase("admin.pedagogique@gmail.com").orElseThrow().getId();
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                id.toString(), null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
    }

    @AfterEach
    void deconnecter() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void rechercheComptesParNomPrenomEmailEtRole() {
        assertEquals(1, administration.rechercherComptes("etudiants", "  KACEM LINA  ", 0).getTotalElements());
        assertEquals(1, administration.rechercherComptes("etudiants", "lina.kacem@", 0).getTotalElements());
        assertEquals(1, administration.rechercherComptes("enseignants", "amine", 0).getTotalElements());
        assertEquals(0, administration.rechercherComptes("enseignants", "lina", 0).getTotalElements());
        assertEquals(0, administration.rechercherComptes("etudiants", "%", 0).getTotalElements());
    }

    @Test
    void pagesDeSixComptesEtOrdreStable() {
        for (int i = 1; i <= 7; i++) {
            Etudiant etudiant = new Etudiant();
            etudiant.setRole(Role.ETUDIANT);
            etudiant.setNom("Gharbi");
            etudiant.setPrenom("Alternance " + i);
            etudiant.setEmail("alternance." + i + "@iit.tn");
            etudiant.setFormation("GLID");
            etudiants.save(etudiant);
        }
        Page<Utilisateur> page1 = administration.rechercherComptes("etudiants", "alternance", -1);
        Page<Utilisateur> page2 = administration.rechercherComptes("etudiants", "alternance", 1);
        assertEquals(6, page1.getSize());
        assertEquals(6, page1.getNumberOfElements());
        assertEquals(7, page1.getTotalElements());
        assertEquals(1, page2.getNumberOfElements());
        assertEquals(2, page2.getTotalPages());
        assertFalse(page1.getContent().contains(page2.getContent().get(0)));
        assertEquals(1, administration.rechercherComptes("etudiants", "alternance", 99).getNumber());
    }

    @Test
    void filtresDeStagesCombinables() {
        Etudiant lina = etudiants.findByEmailIgnoreCase("lina.kacem@gmail.com").orElseThrow();
        Enseignant amine = enseignants.findByEmailIgnoreCase("amine.mansour@gmail.com").orElseThrow();
        Stage stageLina = stages.findByEtudiant(lina).get(0);
        Long entreprise = stageLina.getEntreprise().getId();
        assertEquals(1, service.rechercher("SUIVI", StatutStage.EN_COURS,
                lina.getId(), amine.getId(), entreprise, 0).getTotalElements());
        assertEquals(0, service.rechercher("SUIVI", StatutStage.PLANIFIE,
                lina.getId(), amine.getId(), entreprise, 0).getTotalElements());
        assertEquals(0, service.rechercher("", null, null, 0L, null, 0).getTotalElements());

        Stage sansEncadrant = new Stage();
        sansEncadrant.setSujet("Portail de suivi");
        sansEncadrant.setEtudiant(lina);
        sansEncadrant.setEntreprise(stageLina.getEntreprise());
        sansEncadrant.setDateDebut(Date.valueOf("2026-01-01"));
        sansEncadrant.setDateFin(Date.valueOf("2026-05-01"));
        sansEncadrant.setStatut(StatutStage.ANNULE);
        stages.save(sansEncadrant);
        assertEquals(1, service.rechercher("Portail", StatutStage.ANNULE, null, 0L,
                entreprise, 0).getTotalElements());
        assertEquals(1, service.rechercher("", StatutStage.ANNULE, null, null,
                null, 0).getTotalElements());
    }

    @Test
    void paginationDesStagesFiltres() {
        Etudiant lina = etudiants.findByEmailIgnoreCase("lina.kacem@gmail.com").orElseThrow();
        Stage origine = stages.findByEtudiant(lina).get(0);
        for (int i = 1; i <= 7; i++) {
            Stage archive = new Stage();
            archive.setSujet("Historique universitaire " + i);
            archive.setEtudiant(lina);
            archive.setEntreprise(origine.getEntreprise());
            archive.setEnseignant(origine.getEnseignant());
            archive.setDateDebut(Date.valueOf("2025-01-01"));
            archive.setDateFin(Date.valueOf("2025-06-30"));
            archive.setStatut(StatutStage.TERMINE);
            stages.save(archive);
        }
        Page<Stage> page1 = service.rechercher("historique", StatutStage.TERMINE, null, null, null, 0);
        Page<Stage> page2 = service.rechercher("historique", StatutStage.TERMINE, null, null, null, 1);
        assertEquals(7, page1.getTotalElements());
        assertEquals(6, page1.getSize());
        assertEquals(6, page1.getNumberOfElements());
        assertEquals(1, page2.getNumberOfElements());
        assertEquals(2, page2.getTotalPages());
        assertTrue(page2.getContent().get(0).getId() > page1.getContent().get(5).getId());
    }
}
