package tn.iit.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.Utilisateur;


public interface UtilisateurRepository extends JpaRepository<Utilisateur, String> {

}
