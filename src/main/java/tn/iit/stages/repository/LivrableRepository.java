package tn.iit.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.Livrable;
import java.util.List;
import tn.iit.stages.entity.Stage;

public interface LivrableRepository extends JpaRepository<Livrable, Long> {
    List<Livrable> findByStage(Stage stage);
}
