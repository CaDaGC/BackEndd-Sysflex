package pe.edu.upeu.sysflex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upeu.sysflex.entity.Servicio;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ServicioRepository extends JpaRepository<Servicio, Long> {
    Optional<Servicio> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);

    @Query("SELECT MAX(s.codigo) FROM Servicio s WHERE s.codigo LIKE 'SE%'")
    String findMaxCodigo();

    List<Servicio> findByFecha(LocalDate fecha);

    @Query("SELECT s FROM Servicio s WHERE s.estado.estado = :estado")
    List<Servicio> findByEstadoNombre(@Param("estado") String estado);

    @Query("SELECT s FROM Servicio s WHERE UPPER(s.codigo) LIKE UPPER(CONCAT('%', :codigo, '%'))")
    List<Servicio> findByCodigoContainingIgnoreCase(@Param("codigo") String codigo);
}
