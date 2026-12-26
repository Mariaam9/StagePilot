package tn.iit.stages.rest;


import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.dto.*;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.mapper.*;
import tn.iit.stages.service.*;

@RestController
@RequestMapping("/api/enseignant")
public class EnseignantRestController {
    private final StageService stages;
    private final SuiviService suivi;
    private final StageMapper stageMapper;
    private final SuiviMapper suiviMapper;

    public EnseignantRestController(StageService stages, SuiviService suivi,
            StageMapper stageMapper, SuiviMapper suiviMapper) {
        this.stages = stages;
        this.suivi = suivi;
        this.stageMapper = stageMapper;
        this.suiviMapper = suiviMapper;
    }

    @GetMapping("/stages")
    public List<StageVueDto> stages() { return stageMapper.versListe(stages.mesStages()); }

    @GetMapping("/stages/{id}")
    public StageVueDto stage(@PathVariable Long id) { return stageMapper.versVue(stages.consulter(id)); }

    @GetMapping("/stages/{id}/avancements")
    public List<AvancementDto> avancements(@PathVariable Long id) {
        return suiviMapper.versListeAvancement(suivi.avancements(id));
    }

    @GetMapping("/stages/{id}/livrables")
    public List<LivrableDto> livrables(@PathVariable Long id) {
        return suiviMapper.versListeLivrable(suivi.livrables(id));
    }

    @GetMapping("/stages/{id}/reunions")
    public List<ReunionDto> reunions(@PathVariable Long id) {
        return suiviMapper.versListeReunion(suivi.reunions(id));
    }

    @PostMapping("/stages/{id}/reunions")
    public ResponseEntity<ReunionDto> creerReunion(@PathVariable Long id, @Valid @RequestBody ReunionDto dto) {
        dto.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(suiviMapper.versDto(suivi.enregistrerReunion(id, dto)));
    }

    @PutMapping("/stages/{id}/reunions/{reunionId}")
    public ReunionDto modifierReunion(@PathVariable Long id, @PathVariable Long reunionId, @Valid @RequestBody ReunionDto dto) {
        dto.setId(reunionId);
        return suiviMapper.versDto(suivi.enregistrerReunion(id, dto));
    }

    @DeleteMapping("/stages/{id}/reunions/{reunionId}")
    public ResponseEntity<Void> supprimerReunion(@PathVariable Long id, @PathVariable Long reunionId) {
        suivi.supprimerReunion(id, reunionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stages/{id}/observations")
    public List<ObservationDto> observations(@PathVariable Long id) {
        return suiviMapper.versListeObservation(suivi.observations(id));
    }

    @PostMapping("/stages/{id}/observations")
    public ResponseEntity<ObservationDto> observer(@PathVariable Long id, @Valid @RequestBody ObservationDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(suiviMapper.versDto(suivi.ajouterObservation(id, dto)));
    }

    @GetMapping("/stages/{id}/etapes")
    public List<EtapeDto> etapes(@PathVariable Long id) {
        return suiviMapper.versListeEtape(suivi.etapes(id));
    }

    @PutMapping("/stages/{id}/etapes/{etapeId}")
    public ResponseEntity<Void> valider(@PathVariable Long id, @PathVariable Long etapeId, @RequestParam StatutEtape statut) {
        suivi.validerEtape(id, etapeId, statut);
        return ResponseEntity.noContent().build();
    }
}
