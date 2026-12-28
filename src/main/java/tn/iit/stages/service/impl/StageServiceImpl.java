package tn.iit.stages.service.impl;


import java.util.List;
import java.util.Map;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Service;
import tn.iit.stages.config.UtilisateurCourant;
import tn.iit.stages.dto.StageDto;
import tn.iit.stages.entity.*;
import tn.iit.stages.exception.*;
import tn.iit.stages.repository.*;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.Pagination;
import tn.iit.stages.service.StrategieStatistique;

@Service
@Transactional
public class StageServiceImpl implements StageService {
    private final StageRepository stages;
    private final EtudiantRepository etudiants;
    private final EnseignantRepository enseignants;
    private final EntrepriseRepository entreprises;
    private final EtapeStageRepository etapes;
    private final UtilisateurCourant courant;
    private final List<StrategieStatistique> strategies;

    public StageServiceImpl(StageRepository stages, EtudiantRepository etudiants,
            EnseignantRepository enseignants, EntrepriseRepository entreprises,
            EtapeStageRepository etapes, UtilisateurCourant courant, List<StrategieStatistique> strategies) {
        this.stages = stages;
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.entreprises = entreprises;
        this.etapes = etapes;
        this.courant = courant;
        this.strategies = strategies;
    }

    @Secured("ROLE_ADMIN")
    public Page<Stage> rechercher(String motCle, int page) {
        return rechercher(motCle, null, null, null, null, page);
    }

    @Secured("ROLE_ADMIN")
    public Page<Stage> rechercher(String motCle, StatutStage statut, Long etudiantId,
                                   Long enseignantId, Long entrepriseId, int page) {
        String recherche = motCle == null ? "" : motCle.strip();
        return Pagination.charger(page, Sort.by("id"),
                pageable -> stages.rechercherParFiltres(recherche, statut, etudiantId,
                        enseignantId, entrepriseId, pageable));
    }

    @Secured({"ROLE_ENSEIGNANT", "ROLE_ETUDIANT"})
    public List<Stage> mesStages() {
        if (courant.aRole("ROLE_ENSEIGNANT")) {
            return stages.findByEnseignant(chargerEnseignant(courant.id()));
        }
        return stages.findByEtudiant(chargerEtudiant(courant.id()));
    }

    @Secured({"ROLE_ADMIN", "ROLE_ENSEIGNANT", "ROLE_ETUDIANT"})
    public Stage consulter(Long id) {
        Stage stage = chercher(id);
        if (courant.aRole("ROLE_ADMIN")) return stage;
        if (courant.aRole("ROLE_ETUDIANT") && stage.getEtudiant().getId().equals(courant.id())) return stage;
        if (courant.aRole("ROLE_ENSEIGNANT") && stage.getEnseignant() != null
                && stage.getEnseignant().getId().equals(courant.id())) return stage;
        throw new AccessDeniedException("Vous n'avez pas accès à ce stage.");
    }

    @Secured("ROLE_ADMIN")
    public Stage enregistrer(StageDto dto) {
        verifierDates(dto);
        Stage stage = dto.getId() == null ? new Stage() : chercher(dto.getId());
        Etudiant etudiant = chargerEtudiant(dto.getEtudiantId());
        if (dto.getId() != null && !stage.getEtudiant().getId().equals(etudiant.getId())) {
            throw new RegleMetierException("L’étudiant d’un stage existant ne peut pas être changé.");
        }
        // Modifier un stage clôturé n'ajoute aucun stage actif à l'étudiant.
        if (stage.getStatut().estActif()) verifierStageActif(etudiant, dto.getId());
        if ((stage.getStatut().permetReunions() || stage.getStatut() == StatutStage.TERMINE)
                && dto.getEnseignantId() == null) {
            throw new RegleMetierException("Un stage approuvé, en cours ou terminé doit conserver un encadrant.");
        }
        if (stage.getStatut() == StatutStage.EN_COURS
                && Stage.dateCivile(dto.getDateDebut()).isAfter(java.time.LocalDate.now())) {
            throw new RegleMetierException("Un stage en cours ne peut pas avoir une date de début future.");
        }
        stage.setEtudiant(etudiant);
        stage.setEnseignant(dto.getEnseignantId() == null
                ? null : chargerEnseignant(dto.getEnseignantId()));
        stage.setEntreprise(entreprises.findById(dto.getEntrepriseId()).orElseThrow(
                () -> new EntiteIntrouvableException("Entreprise introuvable.")));
        stage.setSujet(dto.getSujet());
        stage.setDateDebut(dto.getDateDebut());
        stage.setDateFin(dto.getDateFin());
        Stage enregistre = stages.save(stage);
        if (dto.getId() == null) initialiserEtapes(enregistre);
        return enregistre;
    }

    @Secured("ROLE_ADMIN")
    public Stage affecter(Long id, Long enseignantId) {
        Stage stage = chercher(id);
        if (!stage.getStatut().estActif()) throw new RegleMetierException("Ce stage est clôturé.");
        stage.setEnseignant(chargerEnseignant(enseignantId));
        return stages.save(stage);
    }

    @Secured("ROLE_ADMIN")
    public void changerStatut(Long id, StatutStage statut) {
        Stage stage = chercher(id);
        if (!stage.getStatut().peutPasserVers(statut)) {
            throw new RegleMetierException("Transition de statut non autorisée.");
        }
        if (statut == StatutStage.APPROUVE && stage.getEnseignant() == null) {
            throw new RegleMetierException("Affectez un encadrant avant d'approuver le stage.");
        }
        if (statut == StatutStage.EN_COURS && !stage.peutDemarrer()) {
            throw new RegleMetierException("Le stage doit avoir un encadrant et sa date de début doit être atteinte, sans dépasser la date de fin.");
        }
        stage.setStatut(statut);
        stages.save(stage);
    }

    private Stage chercher(Long id) {
        return stages.findById(id).orElseThrow(() -> new StageIntrouvableException("Stage introuvable."));
    }

    private void verifierDates(StageDto dto) {
        if (dto.getDateDebut() == null || dto.getDateFin() == null || !dto.getDateFin().after(dto.getDateDebut())) {
            throw new AffectationInvalideException("La date de fin doit suivre la date de début.");
        }
    }

    private void verifierStageActif(Etudiant etudiant, Long id) {
        for (Stage stage : stages.chercherStagesActifs(etudiant, List.of(StatutStage.PLANIFIE, StatutStage.APPROUVE, StatutStage.EN_COURS))) {
            if (id == null || !id.equals(stage.getId())) {
                throw new AffectationInvalideException("Cet étudiant possède déjà un stage actif.");
            }
        }
    }

    private Etudiant chargerEtudiant(Long id) {
        return etudiants.findById(id).orElseThrow(() -> new EntiteIntrouvableException("Étudiant introuvable."));
    }

    private Enseignant chargerEnseignant(Long id) {
        return enseignants.findById(id).orElseThrow(() -> new EntiteIntrouvableException("Enseignant introuvable."));
    }

    private void initialiserEtapes(Stage stage) {
        for (String libelle : List.of("Cadrage du sujet", "Réalisation", "Finalisation")) {
            EtapeStage etape = new EtapeStage();
            etape.setLibelle(libelle);
            etape.setStage(stage);
            etapes.save(etape);
        }
    }

    @Secured("ROLE_ADMIN")
    public Map<String, Long> statistiquesParStatut() { return calculer("STATUT"); }

    @Secured("ROLE_ADMIN")
    public Map<String, Long> statistiquesParEntreprise() { return calculer("ENTREPRISE"); }

    @Secured("ROLE_ADMIN")
    public Map<String, Long> statistiquesParEnseignant() { return calculer("ENSEIGNANT"); }

    private Map<String, Long> calculer(String type) {
        for (StrategieStatistique strategie : strategies) {
            if (strategie.type().equals(type)) return strategie.calculer();
        }
        throw new RegleMetierException("Type de statistique inconnu.");
    }

    @Secured("ROLE_ADMIN")
    public long etudiantsSansStage() { return stages.compterEtudiantsSansStage(); }

    @Secured("ROLE_ADMIN")
    public long etudiantsSansEncadrant() {
        return stages.compterEtudiantsSansEncadrant(List.of(StatutStage.PLANIFIE, StatutStage.APPROUVE, StatutStage.EN_COURS));
    }
}
