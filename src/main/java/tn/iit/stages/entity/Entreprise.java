package tn.iit.stages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

@Entity
public class Entreprise {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotNull
    @Size(min = 1, max = 100)
    @Column(length = 100)
    private String nom;

    @NotNull
    @Size(min = 1, max = 200)
    @Column(length = 200)
    private String adresse;

    @NotNull
    @Size(min = 1, max = 100)
    @Column(length = 100)
    private String email;

    @Pattern(regexp = "^(?:\\+216)?(?:[9254][0-9]{7}|36[0-9]{6})$|^$",
            message = "Numéro tunisien de 8 chiffres (9, 2, 5, 36 ou 4), +216 facultatif.")
    @Size(max = 30)
    @Column(length = 30)
    private String telephone;

    public Entreprise() {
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

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }
}
