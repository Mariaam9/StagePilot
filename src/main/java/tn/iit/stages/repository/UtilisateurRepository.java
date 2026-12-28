package tn.iit.stages.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.stages.entity.Role;
import tn.iit.stages.entity.Utilisateur;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByEmailIgnoreCase(String email);

    @Query("""
            select u from Utilisateur u
            where u.role = :role and (
                :motCle = '' or
                locate(lower(:motCle), lower(concat(u.prenom, ' ', u.nom))) > 0 or
                locate(lower(:motCle), lower(concat(u.nom, ' ', u.prenom))) > 0 or
                locate(lower(:motCle), lower(u.email)) > 0
            )
            """)
    Page<Utilisateur> rechercherParRole(@Param("role") Role role,
                                       @Param("motCle") String motCle, Pageable pageable);
}
