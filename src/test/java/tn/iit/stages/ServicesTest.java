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

    private void connecter(String username, String role) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                username, null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }

    @AfterEach
    void deconnecter() { SecurityContextHolder.clearContext(); }

    private Stage stageDe(String username) {
        return stages.findByEtudiant(etudiants.findById(username).orElseThrow()).get(0);
    }

    private StageDto nouveauStage(String username) {
        StageDto dto = new StageDto();
        dto.setSujet("Sujet de test");
        dto.setUsernameEtudiant(username);
        dto.setUsernameEnseignant("enseignant1");
        dto.setEntrepriseId(entreprises.findAll().get(0).getId());
        dto.setDateDebut(Date.valueOf("2027-02-01"));
        dto.setDateFin(Date.valueOf("2027-06-30"));
        return dto;
    }

    @Test
    void unSeulStageActif() {
        connecter("admin", "ADMIN");
        assertThrows(AffectationInvalideException.class, () -> service.enregistrer(nouveauStage("etudiant1")));
    }

    @Test
    void datesInvalides() {
        connecter("admin", "ADMIN");
        StageDto dto = nouveauStage("etudiant3");
        dto.setDateFin(Date.valueOf("2027-01-01"));
        assertThrows(AffectationInvalideException.class, () -> service.enregistrer(dto));
    }

    @Test
    void creationStageEtEtapes() {
        connecter("admin", "ADMIN");
        Stage stage = service.enregistrer(nouveauStage("etudiant3"));
        assertEquals(StatutStage.PLANIFIE, stage.getStatut());
        assertEquals(3, suivi.etapes(stage.getId()).size());
    }

    @Test
    void transitionInterdite() {
        connecter("admin", "ADMIN");
        Long id = stageDe("etudiant2").getId();
        assertThrows(RegleMetierException.class, () -> service.changerStatut(id, StatutStage.TERMINE));
    }

    @Test
    void etudiantNAccedePasAuxAutresStages() {
        connecter("etudiant1", "ETUDIANT");
        assertEquals(1, service.mesStages().size());
        Long id = stageDe("etudiant2").getId();
        assertThrows(AccessDeniedException.class, () -> service.consulter(id));
    }

    @Test
    void enseignantNAccedePasAuxAutresStages() {
        connecter("enseignant1", "ENSEIGNANT");
        assertEquals(1, service.mesStages().size());
        Long id = stageDe("etudiant2").getId();
        ObservationDto dto = new ObservationDto();
        dto.setContenu("Observation");
        assertThrows(AccessDeniedException.class, () -> suivi.ajouterObservation(id, dto));
    }

    @Test
    void validationEtapeEtRefusTransition() {
        connecter("enseignant1", "ENSEIGNANT");
        Long id = stageDe("etudiant1").getId();
        EtapeStage etape = suivi.etapes(id).get(0);
        suivi.validerEtape(id, etape.getId(), StatutEtape.VALIDEE);
        assertEquals(StatutEtape.VALIDEE, etape.getStatut());
        assertThrows(RegleMetierException.class, () -> suivi.validerEtape(id, etape.getId(), StatutEtape.REFUSEE));
    }

    @Test
    void declarationAvancement() {
        connecter("etudiant1", "ETUDIANT");
        Long id = stageDe("etudiant1").getId();
        AvancementDto dto = new AvancementDto();
        dto.setDescription("Réalisation du modèle.");
        assertEquals("Réalisation du modèle.", suivi.declarerAvancement(id, dto).getDescription());
    }

    @Test
    void motDePasseHache() {
        String hash = utilisateurs.findById("admin").orElseThrow().getPassword();
        assertNotEquals("Admin@2027", hash);
        assertTrue(encoder.matches("Admin@2027", hash));
    }
}
