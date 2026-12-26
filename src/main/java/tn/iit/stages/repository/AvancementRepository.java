package tn.iit.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.Avancement;
import java.util.List;
import tn.iit.stages.entity.Stage;

public interface AvancementRepository extends JpaRepository<Avancement, Long> {
    List<Avancement> findByStage(Stage stage);
}
