package tn.iit.stages;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import tn.iit.stages.config.UtilisateurCourant;
import tn.iit.stages.dto.*;
import tn.iit.stages.entity.*;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.repository.*;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.impl.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CycleStageUnitaireTest {
    private StageRepository repository;
    private StageServiceImpl service;
    private Stage stage;
    private final LocalDate jour = LocalDate.now();

    @BeforeEach void preparer() {
        repository = mock(StageRepository.class);
        service = new StageServiceImpl(repository, mock(EtudiantRepository.class),
                mock(EnseignantRepository.class), mock(EntrepriseRepository.class),
                mock(EtapeStageRepository.class), mock(UtilisateurCourant.class), List.of());
        stage = new Stage();
        stage.setId(1L);
        stage.setEnseignant(new Enseignant());
        stage.setDateDebut(Date.valueOf(jour.plusDays(2)));
        stage.setDateFin(Date.valueOf(jour.plusMonths(2)));
        when(repository.findById(1L)).thenReturn(Optional.of(stage));
    }

    @Test void approbationFuturePossibleMaisDemarrageRefuse() {
        service.changerStatut(1L, StatutStage.APPROUVE);
        assertEquals(StatutStage.APPROUVE, stage.getStatut());
        clearInvocations(repository);
        assertThrows(RegleMetierException.class, () -> service.changerStatut(1L, StatutStage.EN_COURS));
        assertEquals(StatutStage.APPROUVE, stage.getStatut());
        verify(repository, never()).save(any());
    }

    @Test void approbationSansEncadrantRefusee() {
        stage.setEnseignant(null);
        assertThrows(RegleMetierException.class, () -> service.changerStatut(1L, StatutStage.APPROUVE));
        verify(repository, never()).save(any());
    }

    @Test void demarrageDirectSansApprobationRefuse() {
        stage.setDateDebut(Date.valueOf(jour.minusDays(1)));
        assertThrows(RegleMetierException.class, () -> service.changerStatut(1L, StatutStage.EN_COURS));
    }

    @Test void demarrageDateDebutInclusePuisCloture() {
        stage.setDateDebut(Date.valueOf(jour));
        service.changerStatut(1L, StatutStage.APPROUVE);
        service.changerStatut(1L, StatutStage.EN_COURS);
        assertEquals(StatutStage.EN_COURS, stage.getStatut());
        service.changerStatut(1L, StatutStage.TERMINE);
        assertEquals(StatutStage.TERMINE, stage.getStatut());
        assertThrows(RegleMetierException.class, () -> service.changerStatut(1L, StatutStage.EN_COURS));
    }

    @Test void demarrageDateFinIncluse() {
        stage.setStatut(StatutStage.APPROUVE);
        stage.setDateDebut(Date.valueOf(jour.minusDays(1)));
        stage.setDateFin(Date.valueOf(jour));
        service.changerStatut(1L, StatutStage.EN_COURS);
        assertEquals(StatutStage.EN_COURS, stage.getStatut());
    }

    @Test void demarrageApresDateFinRefuse() {
        stage.setStatut(StatutStage.APPROUVE);
        stage.setDateDebut(Date.valueOf(jour.minusDays(3)));
        stage.setDateFin(Date.valueOf(jour.minusDays(1)));
        assertThrows(RegleMetierException.class, () -> service.changerStatut(1L, StatutStage.EN_COURS));
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = StatutStage.class, names = {"PLANIFIE","APPROUVE","TERMINE","ANNULE"})
    void ecrituresDeSuiviInterditesHorsStageEnCours(StatutStage statut) {
        stage.setStatut(statut);
        StageService stages = mock(StageService.class);
        when(stages.consulter(1L)).thenReturn(stage);
        AvancementRepository avances = mock(AvancementRepository.class);
        LivrableRepository livrables = mock(LivrableRepository.class);
        ObservationRepository observations = mock(ObservationRepository.class);
        EtapeStageRepository etapes = mock(EtapeStageRepository.class);
        SuiviServiceImpl suivi = new SuiviServiceImpl(stages, etapes, avances, livrables,
                mock(ReunionSuiviRepository.class), observations);
        AvancementDto a = new AvancementDto(); a.setDescription("Analyse");
        LivrableDto l = new LivrableDto(); l.setTitre("Rapport"); l.setDescription("Conception");
        ObservationDto o = new ObservationDto(); o.setContenu("Conseil");
        assertThrows(RegleMetierException.class, () -> suivi.declarerAvancement(1L, a));
        assertThrows(RegleMetierException.class, () -> suivi.deposerLivrable(1L, l));
        assertThrows(RegleMetierException.class, () -> suivi.ajouterObservation(1L, o));
        assertThrows(RegleMetierException.class, () -> suivi.validerEtape(1L, 1L, StatutEtape.VALIDEE));
        verifyNoInteractions(avances, livrables, observations, etapes);
    }

    @Test void reunionAutoriseeAvantDemarrageSiApprouve() {
        stage.setStatut(StatutStage.APPROUVE);
        StageService stages = mock(StageService.class);
        when(stages.consulter(1L)).thenReturn(stage);
        ReunionSuiviRepository reunions = mock(ReunionSuiviRepository.class);
        SuiviServiceImpl suivi = new SuiviServiceImpl(stages, mock(EtapeStageRepository.class),
                mock(AvancementRepository.class), mock(LivrableRepository.class), reunions,
                mock(ObservationRepository.class));
        ReunionDto dto = new ReunionDto();
        dto.setSujet("Préparation"); dto.setDateReunion(Date.valueOf(jour.plusDays(3)));
        when(reunions.save(any(ReunionSuivi.class))).thenAnswer(i -> i.getArgument(0));
        assertEquals(stage, suivi.enregistrerReunion(1L, dto).getStage());
        stage.setStatut(StatutStage.PLANIFIE);
        assertThrows(RegleMetierException.class, () -> suivi.enregistrerReunion(1L, dto));
    }
}
