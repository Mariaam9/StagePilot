package tn.iit.stages.rest;


import java.util.Map;
import java.util.LinkedHashMap;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.dto.*;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.mapper.StageMapper;
import tn.iit.stages.service.StageService;

@RestController
@RequestMapping("/api/admin")
public class AdminRestController {
    private final StageService stages;
    private final StageMapper mapper;

    public AdminRestController(StageService stages, StageMapper mapper) {
        this.stages = stages;
        this.mapper = mapper;
    }

    @GetMapping("/stages")
    public Page<StageVueDto> rechercher(@RequestParam(defaultValue = "") String mc,
            @RequestParam(required = false) StatutStage statut,
            @RequestParam(required = false) Long etudiantId,
            @RequestParam(required = false) Long enseignantId,
            @RequestParam(required = false) Long entrepriseId,
            @RequestParam(defaultValue = "0") int page) {
        return stages.rechercher(mc, statut, etudiantId, enseignantId, entrepriseId, page)
                .map(mapper::versVue);
    }

    @GetMapping("/stages/{id}")
    public StageVueDto consulter(@PathVariable Long id) { return mapper.versVue(stages.consulter(id)); }

    @PostMapping("/stages")
    public ResponseEntity<StageVueDto> creer(@Valid @RequestBody StageDto dto) {
        dto.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.versVue(stages.enregistrer(dto)));
    }

    @PutMapping("/stages/{id}")
    public StageVueDto modifier(@PathVariable Long id, @Valid @RequestBody StageDto dto) {
        dto.setId(id);
        return mapper.versVue(stages.enregistrer(dto));
    }

    @PutMapping("/stages/{id}/statut")
    public ResponseEntity<Void> statut(@PathVariable Long id, @RequestParam StatutStage statut) {
        stages.changerStatut(id, statut);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistiques")
    public Map<String, Object> statistiques() {
        Map<String, Object> resultat = new LinkedHashMap<>();
        resultat.put("parStatut", stages.statistiquesParStatut());
        resultat.put("parEntreprise", stages.statistiquesParEntreprise());
        resultat.put("parEnseignant", stages.statistiquesParEnseignant());
        resultat.put("sansStage", stages.etudiantsSansStage());
        resultat.put("sansEncadrant", stages.etudiantsSansEncadrant());
        return resultat;
    }
}
