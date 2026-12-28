package tn.iit.stages.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.stages.entity.StatutEtape;

public class EtapeDto {
    private Long id;

    @NotNull
    @Size(min = 1, max = 150)
    private String libelle;

    private StatutEtape statut;

    public EtapeDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public StatutEtape getStatut() {
        return statut;
    }

    public void setStatut(StatutEtape statut) {
        this.statut = statut;
    }
}
