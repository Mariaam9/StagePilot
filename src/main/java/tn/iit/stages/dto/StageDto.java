package tn.iit.stages.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

public class StageDto {
    private Long id;

    @NotNull
    @Size(min = 1, max = 200)
    private String sujet;

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date dateDebut;

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date dateFin;

    @NotNull
    @Size(min = 1, max = 60)
    private String usernameEtudiant;

    @Size(min = 0, max = 60)
    private String usernameEnseignant;

    @NotNull
    private Long entrepriseId;

    public StageDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public Date getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(Date dateDebut) {
        this.dateDebut = dateDebut;
    }

    public Date getDateFin() {
        return dateFin;
    }

    public void setDateFin(Date dateFin) {
        this.dateFin = dateFin;
    }

    public String getUsernameEtudiant() {
        return usernameEtudiant;
    }

    public void setUsernameEtudiant(String usernameEtudiant) {
        this.usernameEtudiant = usernameEtudiant;
    }

    public String getUsernameEnseignant() {
        return usernameEnseignant;
    }

    public void setUsernameEnseignant(String usernameEnseignant) {
        this.usernameEnseignant = usernameEnseignant;
    }

    public Long getEntrepriseId() {
        return entrepriseId;
    }

    public void setEntrepriseId(Long entrepriseId) {
        this.entrepriseId = entrepriseId;
    }
}
