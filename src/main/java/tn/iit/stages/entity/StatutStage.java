package tn.iit.stages.entity;

public enum StatutStage {
    PLANIFIE("Planifié"), APPROUVE("Approuvé"), EN_COURS("En cours"),
    TERMINE("Terminé"), ANNULE("Annulé");

    private final String libelle;

    StatutStage(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }

    public boolean estActif() {
        return this == PLANIFIE || this == APPROUVE || this == EN_COURS;
    }

    public boolean permetSuivi() { return this == EN_COURS; }

    public boolean permetReunions() { return this == APPROUVE || this == EN_COURS; }

    public boolean peutPasserVers(StatutStage suivant) {
        return switch (this) {
            case PLANIFIE -> suivant == APPROUVE || suivant == ANNULE;
            case APPROUVE -> suivant == EN_COURS || suivant == ANNULE;
            case EN_COURS -> suivant == TERMINE || suivant == ANNULE;
            case TERMINE, ANNULE -> false;
        };
    }
}
