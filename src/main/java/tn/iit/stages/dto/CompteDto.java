package tn.iit.stages.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CompteDto {
    @NotNull
    @Size(min = 3, max = 60)
    private String username;

    @NotNull
    @Size(min = 1, max = 60)
    private String nom;

    @NotNull
    @Size(min = 1, max = 60)
    private String prenom;

    @NotNull
    @Size(min = 1, max = 100)
    private String email;

    @Size(min = 0, max = 72)
    private String password;

    @Size(min = 0, max = 30)
    private String matricule;

    @Size(min = 0, max = 100)
    private String formation;

    @Size(min = 0, max = 100)
    private String specialite;

    public CompteDto() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }
}
