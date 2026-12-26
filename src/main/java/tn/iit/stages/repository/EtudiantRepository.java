package tn.iit.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.Etudiant;


public interface EtudiantRepository extends JpaRepository<Etudiant, String> {

}
