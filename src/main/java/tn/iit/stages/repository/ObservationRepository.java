package tn.iit.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.Observation;
import java.util.List;
import tn.iit.stages.entity.Stage;

public interface ObservationRepository extends JpaRepository<Observation, Long> {
    List<Observation> findByStage(Stage stage);
}
