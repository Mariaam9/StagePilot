package tn.iit.stages.repository;


import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;

public interface StageRepository extends JpaRepository<Stage, Long> {
    List<Stage> findByEtudiant(Etudiant etudiant);
    List<Stage> findByEnseignant(Enseignant enseignant);
    List<Stage> findByEntreprise(Entreprise entreprise);
    List<Stage> findByStatut(StatutStage statut);
    Page<Stage> findBySujetLike(String sujet, Pageable pageable);

    @Query("""
            select s from Stage s
            left join s.enseignant en
            where (:motCle = '' or locate(lower(:motCle), lower(s.sujet)) > 0)
              and (:statut is null or s.statut = :statut)
              and (:etudiantId is null or s.etudiant.id = :etudiantId)
              and (:entrepriseId is null or s.entreprise.id = :entrepriseId)
              and (:enseignantId is null
                   or (:enseignantId = 0 and en.id is null)
                   or en.id = :enseignantId)
            """)
    Page<Stage> rechercherParFiltres(@Param("motCle") String motCle,
            @Param("statut") StatutStage statut, @Param("etudiantId") Long etudiantId,
            @Param("enseignantId") Long enseignantId, @Param("entrepriseId") Long entrepriseId,
            Pageable pageable);

    @Query("select s from Stage s where s.etudiant = :etudiant and s.statut in :statuts")
    List<Stage> chercherStagesActifs(@Param("etudiant") Etudiant etudiant,
                                   @Param("statuts") List<StatutStage> statuts);

    @Query("select count(s) from Stage s where s.statut = :statut")
    long compterParStatut(@Param("statut") StatutStage statut);

    @Query("select count(s) from Stage s where s.entreprise = :entreprise")
    long compterParEntreprise(@Param("entreprise") Entreprise entreprise);

    @Query("select count(s) from Stage s where s.enseignant = :enseignant")
    long compterParEnseignant(@Param("enseignant") Enseignant enseignant);

    @Query("select count(e) from Etudiant e where not exists (select s.id from Stage s where s.etudiant = e)")
    long compterEtudiantsSansStage();

    @Query("select count(distinct s.etudiant.id) from Stage s where s.enseignant is null and s.statut in :statuts")
    long compterEtudiantsSansEncadrant(@Param("statuts") List<StatutStage> statuts);
}
