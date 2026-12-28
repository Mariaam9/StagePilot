package tn.iit.stages.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import java.util.Locale;
import jakarta.validation.constraints.Size;

public class CompteDto {
    private Long id;

    @NotNull
    @Size(min = 1, max = 60)
    private String nom;

    @NotNull
    @Size(min = 1, max = 60)
    private String prenom;

    @NotBlank
    @Email
    @Pattern(regexp = "^[^\\s@]+@(?:[a-zA-Z0-9](?:[a-zA-Z0-9-]*[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,}$",
            message = "Utilisez le format utilisateur@domaine.extension.")
    @Size(max = 100)
    private String email;

    @Size(min = 0, max = 72)
    private String password;

    @Size(min = 0, max = 100)
    private String formation;

    @Size(min = 0, max = 100)
    private String specialite;

    public CompteDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
        this.email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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
