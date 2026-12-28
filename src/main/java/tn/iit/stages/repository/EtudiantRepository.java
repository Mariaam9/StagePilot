package tn.iit.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import tn.iit.stages.entity.Etudiant;


public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
    Optional<Etudiant> findByEmailIgnoreCase(String email);

}
