package tn.iit.stages;

import static org.junit.jupiter.api.Assertions.*;
import java.sql.Date;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.dto.*;
import tn.iit.stages.entity.*;
import tn.iit.stages.exception.*;
import tn.iit.stages.repository.*;
import tn.iit.stages.service.*;

@SpringBootTest
@Transactional
class ServicesTest {
    @Autowired StageService service;
    @Autowired SuiviService suivi;
    @Autowired EtudiantRepository etudiants;
    @Autowired StageRepository stages;
    @Autowired EntrepriseRepository entreprises;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired PasswordEncoder encoder;
    @Autowired AdministrationService administration;
    @Autowired jakarta.validation.Validator validator;

    private void connecter(String emailPrefix, String role) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                utilisateurs.findByEmailIgnoreCase(emailPrefix + "@gmail.com").orElseThrow().getId().toString(), null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }

    @AfterEach
    void deconnecter() { SecurityContextHolder.clearContext(); }

    private Stage stageDe(String emailPrefix) {
        return stages.findByEtudiant(etudiants.findByEmailIgnoreCase(emailPrefix + "@gmail.com").orElseThrow()).get(0);
    }

    private StageDto nouveauStage(String emailPrefix) {
        StageDto dto = new StageDto();
        dto.setSujet("Sujet de test");
        dto.setEtudiantId(etudiants.findByEmailIgnoreCase(emailPrefix + "@gmail.com").orElseThrow().getId());
        dto.setEnseignantId(utilisateurs.findByEmailIgnoreCase("amine.mansour@gmail.com").orElseThrow().getId());
        dto.setEntrepriseId(entreprises.findAll().get(0).getId());
        dto.setDateDebut(Date.valueOf("2027-02-01"));
        dto.setDateFin(Date.valueOf("2027-06-30"));
        return dto;
    }

    @Test
    void unSeulStageActif() {
        connecter("admin.pedagogique", "ADMIN");
        assertThrows(AffectationInvalideException.class, () -> service.enregistrer(nouveauStage("lina.kacem")));
    }

    @Test
    void datesInvalides() {
        connecter("admin.pedagogique", "ADMIN");
        StageDto dto = nouveauStage("nour.salah");
        dto.setDateFin(Date.valueOf("2027-01-01"));
        assertThrows(AffectationInvalideException.class, () -> service.enregistrer(dto));
    }

    @Test
    void creationStageEtEtapes() {
        connecter("admin.pedagogique", "ADMIN");
        Stage stage = service.enregistrer(nouveauStage("nour.salah"));
        assertEquals(StatutStage.PLANIFIE, stage.getStatut());
        assertEquals(3, suivi.etapes(stage.getId()).size());
    }

    @Test
    void transitionInterdite() {
        connecter("admin.pedagogique", "ADMIN");
        Long id = stageDe("youssef.trabelsi").getId();
        assertThrows(RegleMetierException.class, () -> service.changerStatut(id, StatutStage.TERMINE));
    }

    @Test
    void etudiantNAccedePasAuxAutresStages() {
        connecter("lina.kacem", "ETUDIANT");
        assertEquals(1, service.mesStages().size());
        Long id = stageDe("youssef.trabelsi").getId();
        assertThrows(AccessDeniedException.class, () -> service.consulter(id));
    }

    @Test
    void enseignantNAccedePasAuxAutresStages() {
        connecter("amine.mansour", "ENSEIGNANT");
        assertEquals(1, service.mesStages().size());
        Long id = stageDe("youssef.trabelsi").getId();
        ObservationDto dto = new ObservationDto();
        dto.setContenu("Observation");
        assertThrows(AccessDeniedException.class, () -> suivi.ajouterObservation(id, dto));
    }

    @Test
    void validationEtapeEtRefusTransition() {
        connecter("amine.mansour", "ENSEIGNANT");
        Long id = stageDe("lina.kacem").getId();
        EtapeStage etape = suivi.etapes(id).get(0);
        suivi.validerEtape(id, etape.getId(), StatutEtape.VALIDEE);
        assertEquals(StatutEtape.VALIDEE, etape.getStatut());
        assertThrows(RegleMetierException.class, () -> suivi.validerEtape(id, etape.getId(), StatutEtape.REFUSEE));
    }

    @Test
    void declarationAvancement() {
        connecter("lina.kacem", "ETUDIANT");
        Long id = stageDe("lina.kacem").getId();
        AvancementDto dto = new AvancementDto();
        dto.setDescription("Réalisation du modèle.");
        assertEquals("Réalisation du modèle.", suivi.declarerAvancement(id, dto).getDescription());
    }

    @Test
    void motDePasseHache() {
        String hash = utilisateurs.findByEmailIgnoreCase("admin.pedagogique@gmail.com").orElseThrow().getPassword();
        assertNotEquals("test.2027", hash);
        assertTrue(encoder.matches("test.2027", hash));
    }
    @Test
    void creationCompteAvecIdAutomatiqueEtEmailNormalise() {
        connecter("admin.pedagogique", "ADMIN");
        CompteDto dto = compteTest("  salma.nouri@gmail.com  ");
        administration.enregistrerCompte("etudiants", dto, true);
        Etudiant compte = etudiants.findByEmailIgnoreCase("salma.nouri@gmail.com").orElseThrow();
        assertNotNull(compte.getId());
        assertTrue(compte.getId() > 0);
        assertEquals("salma.nouri@gmail.com", compte.getEmail());
        assertEquals("GLID", compte.getFormation());
        assertEquals(Role.ETUDIANT, compte.getRole());
        assertTrue(compte.isActivated());
        assertTrue(encoder.matches("test.2027", compte.getPassword()));
        assertNull(administration.compte("etudiants", compte.getId()).getPassword());
    }

    @Test
    void emailInvalideEtObligatoire() {
        for (String email : List.of("adresse-invalide", "", "prenom@", "@gmail.com", "prenom nom@gmail.com", "marie@gmail", "marie@gmail.", "marie@.com", "marie@gmail.c")) {
            CompteDto dto = compteTest(email);
            assertTrue(validator.validate(dto).stream()
                    .anyMatch(v -> "email".equals(v.getPropertyPath().toString())));
        }
    }

    @Test
    void emailsValidesSansRestrictionDeDomaine() {
        connecter("admin.pedagogique", "ADMIN");
        for (String email : List.of("recette2027@outlook.com", "prenom.nom@iit.tn", "prenom.nom.extra@gmail.com", "marie@gmail.com", "marie@univ.edu.tn")) {
            CompteDto dto = compteTest(email);
            assertTrue(validator.validateProperty(dto, "email").isEmpty());
            administration.enregistrerCompte("etudiants", dto, true);
            assertTrue(utilisateurs.findByEmailIgnoreCase(email).isPresent());
        }
        assertThrows(RegleMetierException.class,
                () -> administration.enregistrerCompte("etudiants", compteTest("marie@gmail"), true));
    }

    @Test
    void emailUniquePourTousLesRoles() {
        connecter("admin.pedagogique", "ADMIN");
        CompteDto dto = compteTest("AMINE.MANSOUR@GMAIL.COM");
        assertThrows(RegleMetierException.class,
                () -> administration.enregistrerCompte("etudiants", dto, true));
        CompteDto existant = administration.compte("etudiants",
                etudiants.findByEmailIgnoreCase("lina.kacem@gmail.com").orElseThrow().getId());
        existant.setEmail("amine.mansour@gmail.com");
        assertThrows(RegleMetierException.class,
                () -> administration.enregistrerCompte("etudiants", existant, false));
    }

    @Test
    void modificationEmailConserveIdentifiantEtStage() {
        connecter("admin.pedagogique", "ADMIN");
        Etudiant etudiant = etudiants.findByEmailIgnoreCase("lina.kacem@gmail.com").orElseThrow();
        Long id = etudiant.getId();
        Long stageId = stageDe("lina.kacem").getId();
        CompteDto dto = administration.compte("etudiants", id);
        dto.setEmail("lina.nouvelle@gmail.com");
        administration.enregistrerCompte("etudiants", dto, false);
        assertEquals(id, etudiants.findByEmailIgnoreCase(dto.getEmail()).orElseThrow().getId());
        assertEquals(id, stages.findById(stageId).orElseThrow().getEtudiant().getId());
        assertTrue(etudiants.findByEmailIgnoreCase("lina.kacem@gmail.com").isEmpty());
    }

    @Test
    void stageApprouveOccupeToujoursEtudiant() {
        connecter("admin.pedagogique", "ADMIN");
        Stage stage = stageDe("youssef.trabelsi");
        service.changerStatut(stage.getId(), StatutStage.APPROUVE);
        assertThrows(AffectationInvalideException.class, () -> service.enregistrer(nouveauStage("youssef.trabelsi")));
    }

    @Test
    void impossibleRetirerEncadrantStageApprouve() {
        connecter("admin.pedagogique", "ADMIN");
        Stage stage = stageDe("youssef.trabelsi");
        service.changerStatut(stage.getId(), StatutStage.APPROUVE);
        StageDto dto = nouveauStage("youssef.trabelsi");
        dto.setId(stage.getId());
        dto.setEnseignantId(null);
        assertThrows(RegleMetierException.class, () -> service.enregistrer(dto));
    }

    @Test
    void entrepriseTelephoneControleParService() {
        connecter("admin.pedagogique", "ADMIN");
        Entreprise e = new Entreprise();
        e.setNom("Atlas Services"); e.setAdresse("Sfax"); e.setEmail("contact@entreprise.tn");
        e.setTelephone("33123456");
        assertThrows(RegleMetierException.class, () -> administration.enregistrerEntreprise(e));
        e.setTelephone("+21636123456");
        administration.enregistrerEntreprise(e);
        assertNotNull(e.getId());
    }

    private CompteDto compteTest(String email) {
        CompteDto dto = new CompteDto();
        dto.setNom("Test");
        dto.setPrenom("Salma");
        dto.setEmail(email);
        dto.setFormation("GLID");
        dto.setPassword("test.2027");
        return dto;
    }
}
