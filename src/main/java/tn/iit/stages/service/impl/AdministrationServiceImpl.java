package tn.iit.stages.service.impl;


import java.util.List;
import jakarta.transaction.Transactional;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Service;
import tn.iit.stages.dto.CompteDto;
import tn.iit.stages.entity.*;
import tn.iit.stages.exception.*;
import tn.iit.stages.mapper.CompteFactory;
import tn.iit.stages.mapper.CompteMapper;
import tn.iit.stages.repository.*;
import tn.iit.stages.service.AdministrationService;

@Service
@Transactional
@Secured("ROLE_ADMIN")
public class AdministrationServiceImpl implements AdministrationService {
    private final UtilisateurRepository utilisateurs;
    private final EtudiantRepository etudiants;
    private final EnseignantRepository enseignants;
    private final EntrepriseRepository entreprises;
    private final RoleRepository roles;
    private final StageRepository stages;
    private final CompteFactory factory;
    private final CompteMapper mapper;

    public AdministrationServiceImpl(UtilisateurRepository utilisateurs, EtudiantRepository etudiants,
            EnseignantRepository enseignants, EntrepriseRepository entreprises, RoleRepository roles,
            StageRepository stages, CompteFactory factory, CompteMapper mapper) {
        this.utilisateurs = utilisateurs;
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.entreprises = entreprises;
        this.roles = roles;
        this.stages = stages;
        this.factory = factory;
        this.mapper = mapper;
    }

    public List<Etudiant> etudiants() { return etudiants.findAll(); }
    public List<Enseignant> enseignants() { return enseignants.findAll(); }
    public List<Entreprise> entreprises() { return entreprises.findAll(); }

    public CompteDto compte(String type, String username) {
        return mapper.versDto(chargerCompte(type, username));
    }

    public void enregistrerCompte(String type, CompteDto dto, boolean creation) {
        if (creation) {
            if (utilisateurs.existsById(dto.getUsername())) {
                throw new RegleMetierException("Ce nom d'utilisateur existe déjà.");
            }
            Role role = roles.findById(role(type)).orElseThrow(
                    () -> new RegleMetierException("Rôle non initialisé."));
            utilisateurs.save(factory.creer(dto, role));
        } else {
            Utilisateur compte = chargerCompte(type, dto.getUsername());
            factory.modifierProfil(compte, dto);
            if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
                compte.setPassword(factory.hacher(dto.getPassword()));
            }
            utilisateurs.save(compte);
        }
    }

    public void supprimerCompte(String type, String username) {
        Utilisateur compte = chargerCompte(type, username);
        if (compte instanceof Etudiant && !stages.findByEtudiant((Etudiant) compte).isEmpty()) {
            throw new RegleMetierException("Cet étudiant est lié à un stage.");
        }
        if (compte instanceof Enseignant && !stages.findByEnseignant((Enseignant) compte).isEmpty()) {
            throw new RegleMetierException("Cet enseignant est lié à un stage.");
        }
        utilisateurs.delete(compte);
    }

    private Utilisateur chargerCompte(String type, String username) {
        if ("etudiants".equals(type)) {
            return etudiants.findById(username).orElseThrow(() -> new EntiteIntrouvableException("Étudiant introuvable."));
        }
        if ("enseignants".equals(type)) {
            return enseignants.findById(username).orElseThrow(() -> new EntiteIntrouvableException("Enseignant introuvable."));
        }
        throw new RegleMetierException("Type de compte invalide.");
    }

    private String role(String type) {
        if ("etudiants".equals(type)) return "ETUDIANT";
        if ("enseignants".equals(type)) return "ENSEIGNANT";
        throw new RegleMetierException("Type de compte invalide.");
    }

    public Entreprise entreprise(Long id) {
        return entreprises.findById(id).orElseThrow(() -> new EntiteIntrouvableException("Entreprise introuvable."));
    }

    public void enregistrerEntreprise(Entreprise entreprise) {
        if (entreprise.getId() != null) entreprise(entreprise.getId());
        entreprises.save(entreprise);
    }

    public void supprimerEntreprise(Long id) {
        Entreprise entreprise = entreprise(id);
        if (!stages.findByEntreprise(entreprise).isEmpty()) {
            throw new RegleMetierException("Cette entreprise est liée à un stage.");
        }
        entreprises.delete(entreprise);
    }
}
