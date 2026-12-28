package tn.iit.stages.service.impl;


import java.util.List;
import jakarta.transaction.Transactional;
import jakarta.validation.Validator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Service;
import tn.iit.stages.dto.CompteDto;
import tn.iit.stages.entity.*;
import tn.iit.stages.exception.*;
import tn.iit.stages.mapper.CompteFactory;
import tn.iit.stages.mapper.CompteMapper;
import tn.iit.stages.repository.*;
import tn.iit.stages.service.AdministrationService;
import tn.iit.stages.service.Pagination;

@Service
@Transactional
@Secured("ROLE_ADMIN")
public class AdministrationServiceImpl implements AdministrationService {
    private final UtilisateurRepository utilisateurs;
    private final EtudiantRepository etudiants;
    private final EnseignantRepository enseignants;
    private final EntrepriseRepository entreprises;
    private final StageRepository stages;
    private final CompteFactory factory;
    private final CompteMapper mapper;
    private final Validator validator;

    public AdministrationServiceImpl(UtilisateurRepository utilisateurs, EtudiantRepository etudiants,
            EnseignantRepository enseignants, EntrepriseRepository entreprises,
            StageRepository stages, CompteFactory factory, CompteMapper mapper, Validator validator) {
        this.utilisateurs = utilisateurs;
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.entreprises = entreprises;
        this.stages = stages;
        this.factory = factory;
        this.mapper = mapper;
        this.validator = validator;
    }

    public List<Etudiant> etudiants() { return etudiants.findAll(); }
    public List<Enseignant> enseignants() { return enseignants.findAll(); }
    public List<Entreprise> entreprises() { return entreprises.findAll(); }

    public Page<Utilisateur> rechercherComptes(String type, String motCle, int page) {
        Role roleCompte = role(type);
        String recherche = motCle == null ? "" : motCle.strip();
        return Pagination.charger(page, Sort.by("nom", "prenom", "id"),
                pageable -> utilisateurs.rechercherParRole(roleCompte, recherche, pageable));
    }

    public CompteDto compte(String type, Long id) {
        return mapper.versDto(chargerCompte(type, id));
    }

    public void enregistrerCompte(String type, CompteDto dto, boolean creation) {
        if (!validator.validateProperty(dto, "email").isEmpty()) {
            throw new RegleMetierException("Renseignez une adresse e-mail valide au format utilisateur@domaine.extension (100 caractères maximum).");
        }
        Utilisateur existant = utilisateurs.findByEmailIgnoreCase(dto.getEmail()).orElse(null);
        if (existant != null && (creation || !existant.getId().equals(dto.getId()))) {
            throw new RegleMetierException("Cette adresse e-mail est déjà utilisée.");
        }
        if (creation) {
            Role role = role(type);
            utilisateurs.save(factory.creer(dto, role));
        } else {
            if (dto.getId() == null) throw new RegleMetierException("Identifiant de compte manquant.");
            Utilisateur compte = chargerCompte(type, dto.getId());
            factory.modifierProfil(compte, dto);
            if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
                compte.setPassword(factory.hacher(dto.getPassword()));
            }
            utilisateurs.save(compte);
        }
    }

    public void supprimerCompte(String type, Long id) {
        Utilisateur compte = chargerCompte(type, id);
        if (compte instanceof Etudiant && !stages.findByEtudiant((Etudiant) compte).isEmpty()) {
            throw new RegleMetierException("Cet étudiant est lié à un stage.");
        }
        if (compte instanceof Enseignant && !stages.findByEnseignant((Enseignant) compte).isEmpty()) {
            throw new RegleMetierException("Cet enseignant est lié à un stage.");
        }
        utilisateurs.delete(compte);
    }

    private Utilisateur chargerCompte(String type, Long id) {
        if ("etudiants".equals(type)) {
            return etudiants.findById(id).orElseThrow(() -> new EntiteIntrouvableException("Étudiant introuvable."));
        }
        if ("enseignants".equals(type)) {
            return enseignants.findById(id).orElseThrow(() -> new EntiteIntrouvableException("Enseignant introuvable."));
        }
        throw new RegleMetierException("Type de compte invalide.");
    }

    private Role role(String type) {
        if ("etudiants".equals(type)) return Role.ETUDIANT;
        if ("enseignants".equals(type)) return Role.ENSEIGNANT;
        throw new RegleMetierException("Type de compte invalide.");
    }

    public Entreprise entreprise(Long id) {
        return entreprises.findById(id).orElseThrow(() -> new EntiteIntrouvableException("Entreprise introuvable."));
    }

    public void enregistrerEntreprise(Entreprise entreprise) {
        if (!validator.validateProperty(entreprise, "telephone").isEmpty()) {
            throw new RegleMetierException("Numéro tunisien de 8 chiffres (9, 2, 5, 36 ou 4), +216 facultatif.");
        }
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
