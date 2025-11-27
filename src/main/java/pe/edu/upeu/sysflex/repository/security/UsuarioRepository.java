package pe.edu.upeu.sysflex.repository.security;


import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.sysflex.entity.security.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);
}