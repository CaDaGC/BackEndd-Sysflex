package pe.edu.upeu.sysflex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upeu.sysflex.entity.Estado;

import java.util.List;
import java.util.Optional;

@Repository
public interface EstadoRepository extends JpaRepository<Estado, Long> {
    Optional<Estado> findByEstado(String estado);

    @Query("SELECT e FROM Estado e WHERE e.estado IN :estados")
    List<Estado> findByEstados(@Param("estados") List<String> estados);
}
