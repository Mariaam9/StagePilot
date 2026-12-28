package tn.iit.stages;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import tn.iit.stages.entity.StatutStage;

class StatutStageTest {
    @Test
    void toutesLesTransitions() {
        Map<StatutStage, Set<StatutStage>> autorisees = Map.of(
            StatutStage.PLANIFIE, Set.of(StatutStage.APPROUVE, StatutStage.ANNULE),
            StatutStage.APPROUVE, Set.of(StatutStage.EN_COURS, StatutStage.ANNULE),
            StatutStage.EN_COURS, Set.of(StatutStage.TERMINE, StatutStage.ANNULE),
            StatutStage.TERMINE, Set.of(),
            StatutStage.ANNULE, Set.of());
        for (StatutStage actuel : StatutStage.values()) {
            for (StatutStage suivant : StatutStage.values()) {
                assertEquals(autorisees.get(actuel).contains(suivant), actuel.peutPasserVers(suivant),
                        actuel + " -> " + suivant);
            }
        }
    }

    @Test
    void droitsDeSuiviParStatut() {
        for (StatutStage statut : StatutStage.values()) {
            assertEquals(Set.of(StatutStage.PLANIFIE, StatutStage.APPROUVE, StatutStage.EN_COURS).contains(statut), statut.estActif());
            assertEquals(statut == StatutStage.EN_COURS, statut.permetSuivi());
            assertEquals(Set.of(StatutStage.APPROUVE, StatutStage.EN_COURS).contains(statut), statut.permetReunions());
        }
    }
}
