package tn.iit.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import tn.iit.stages.entity.Enseignant;


public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {
    Optional<Enseignant> findByEmailIgnoreCase(String email);

}
