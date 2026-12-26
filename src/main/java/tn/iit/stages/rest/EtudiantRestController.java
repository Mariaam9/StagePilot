package tn.iit.stages.rest;


import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.dto.*;
import tn.iit.stages.mapper.*;
import tn.iit.stages.service.*;

@RestController
@RequestMapping("/api/etudiant")
public class EtudiantRestController {
    private final StageService stages;
    private final SuiviService suivi;
    private final StageMapper stageMapper;
    private final SuiviMapper suiviMapper;

    public EtudiantRestController(StageService stages, SuiviService suivi,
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

    @PostMapping("/stages/{id}/avancements")
    public ResponseEntity<AvancementDto> declarer(@PathVariable Long id, @Valid @RequestBody AvancementDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(suiviMapper.versDto(suivi.declarerAvancement(id, dto)));
    }

    @GetMapping("/stages/{id}/livrables")
    public List<LivrableDto> livrables(@PathVariable Long id) {
        return suiviMapper.versListeLivrable(suivi.livrables(id));
    }

    @PostMapping("/stages/{id}/livrables")
    public ResponseEntity<LivrableDto> deposer(@PathVariable Long id, @Valid @RequestBody LivrableDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(suiviMapper.versDto(suivi.deposerLivrable(id, dto)));
    }

    @GetMapping("/stages/{id}/reunions")
    public List<ReunionDto> reunions(@PathVariable Long id) {
        return suiviMapper.versListeReunion(suivi.reunions(id));
    }

    @GetMapping("/stages/{id}/observations")
    public List<ObservationDto> observations(@PathVariable Long id) {
        return suiviMapper.versListeObservation(suivi.observations(id));
    }

    @GetMapping("/stages/{id}/etapes")
    public List<EtapeDto> etapes(@PathVariable Long id) {
        return suiviMapper.versListeEtape(suivi.etapes(id));
    }
}
