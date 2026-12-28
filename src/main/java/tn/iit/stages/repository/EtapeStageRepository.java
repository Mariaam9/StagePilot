package tn.iit.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.EtapeStage;
import java.util.List;
import tn.iit.stages.entity.Stage;

public interface EtapeStageRepository extends JpaRepository<EtapeStage, Long> {
    List<EtapeStage> findByStage(Stage stage);
}
