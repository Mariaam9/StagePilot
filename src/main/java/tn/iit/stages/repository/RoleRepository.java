package tn.iit.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.Role;


public interface RoleRepository extends JpaRepository<Role, String> {

}
