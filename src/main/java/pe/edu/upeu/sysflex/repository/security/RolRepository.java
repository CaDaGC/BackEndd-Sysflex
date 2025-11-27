package pe.edu.upeu.sysflex.repository.security;


import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.sysflex.entity.security.Rol;

import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Long> {
    Optional<Rol> findByNombre(String nombre);
}
