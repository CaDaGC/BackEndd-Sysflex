package pe.edu.upeu.sysflex.repository.security;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.sysflex.entity.security.GrantedPermission;

import java.util.List;

public interface GrantedPermissionRepository extends JpaRepository<GrantedPermission, Long> {

    List<GrantedPermission> findByRolId(Long rolId);
}