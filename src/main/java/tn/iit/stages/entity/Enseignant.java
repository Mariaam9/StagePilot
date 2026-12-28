package tn.iit.stages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@DiscriminatorValue("ENSEIGNANT")
public class Enseignant extends Utilisateur {
    @NotNull
    @Size(min = 1, max = 100)
    @Column(length = 100)
    private String specialite;

    public Enseignant() {
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }
}
