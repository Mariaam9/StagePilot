package tn.iit.stages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@DiscriminatorValue("ETUDIANT")
public class Etudiant extends Utilisateur {
    @NotNull
    @Size(min = 1, max = 30)
    @Column(length = 30)
    private String matricule;

    @NotNull
    @Size(min = 1, max = 100)
    @Column(length = 100)
    private String formation;

    public Etudiant() {
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getFormation() {
        return formation;
    }

    public void setFormation(String formation) {
        this.formation = formation;
    }
}
