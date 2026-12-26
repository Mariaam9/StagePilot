package tn.iit.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.Administrateur;


public interface AdministrateurRepository extends JpaRepository<Administrateur, String> {

}
