package tn.iit.stages.mapper;


import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tn.iit.stages.dto.CompteDto;
import tn.iit.stages.entity.*;
import tn.iit.stages.exception.RegleMetierException;

@Component
public class CompteFactory {
    private final PasswordEncoder passwordEncoder;

    public CompteFactory(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public Utilisateur creer(CompteDto dto, Role role) {
        Utilisateur utilisateur;
        switch (role.getRole()) {
            case "ADMIN": utilisateur = new Administrateur(); break;
            case "ENSEIGNANT": utilisateur = new Enseignant(); break;
            case "ETUDIANT": utilisateur = new Etudiant(); break;
            default: throw new RegleMetierException("Rôle inconnu.");
        }
        utilisateur.setUsername(dto.getUsername());
        utilisateur.setActived(true);
        utilisateur.getRoles().add(role);
        modifierProfil(utilisateur, dto);
        utilisateur.setPassword(hacher(dto.getPassword()));
        return utilisateur;
    }

    public void modifierProfil(Utilisateur utilisateur, CompteDto dto) {
        utilisateur.setNom(dto.getNom());
        utilisateur.setPrenom(dto.getPrenom());
        utilisateur.setEmail(dto.getEmail());
        if (utilisateur instanceof Etudiant) {
            Etudiant etudiant = (Etudiant) utilisateur;
            etudiant.setMatricule(obligatoire(dto.getMatricule(), "Matricule"));
            etudiant.setFormation(obligatoire(dto.getFormation(), "Formation"));
        }
        if (utilisateur instanceof Enseignant) {
            ((Enseignant) utilisateur).setSpecialite(obligatoire(dto.getSpecialite(), "Spécialité"));
        }
    }

    public String hacher(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < 8) {
            throw new RegleMetierException("Le mot de passe doit contenir au moins 8 caractères.");
        }
        return passwordEncoder.encode(motDePasse);
    }

    private String obligatoire(String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) {
            throw new RegleMetierException(champ + " obligatoire.");
        }
        return valeur;
    }
}
