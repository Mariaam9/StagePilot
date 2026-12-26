package tn.iit.stages.entity;


public enum StatutStage {
    PLANIFIE, EN_COURS, TERMINE, ANNULE;

    public boolean estActif() {
        return this == PLANIFIE || this == EN_COURS;
    }

    public boolean peutPasserVers(StatutStage suivant) {
        if (this == PLANIFIE) {
            return suivant == EN_COURS || suivant == ANNULE;
        }
        if (this == EN_COURS) {
            return suivant == TERMINE || suivant == ANNULE;
        }
        return false;
    }
}
