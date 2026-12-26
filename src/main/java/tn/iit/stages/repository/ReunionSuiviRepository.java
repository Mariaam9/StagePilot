package tn.iit.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.ReunionSuivi;
import java.util.List;
import tn.iit.stages.entity.Stage;

public interface ReunionSuiviRepository extends JpaRepository<ReunionSuivi, Long> {
    List<ReunionSuivi> findByStage(Stage stage);
}
