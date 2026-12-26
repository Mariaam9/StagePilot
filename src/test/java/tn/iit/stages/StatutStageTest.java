package tn.iit.stages;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import tn.iit.stages.entity.StatutStage;

class StatutStageTest {
    @Test
    void transitions() {
        assertTrue(StatutStage.PLANIFIE.peutPasserVers(StatutStage.EN_COURS));
        assertTrue(StatutStage.EN_COURS.peutPasserVers(StatutStage.TERMINE));
        assertFalse(StatutStage.PLANIFIE.peutPasserVers(StatutStage.TERMINE));
        assertFalse(StatutStage.TERMINE.peutPasserVers(StatutStage.EN_COURS));
    }
}
