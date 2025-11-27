package pe.edu.upeu.sysflex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upeu.sysflex.entity.Pago;

import java.util.List;
import java.util.Optional;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {
    Optional<Pago> findByServicioId(Long servicioId);

    List<Pago> findByEstado_Estado(String estado);
    boolean existsByServicioId(Long servicioId);

    @Query("SELECT p FROM Pago p WHERE p.servicio.id = :servicioId")
    Optional<Pago> findPagoByServicioId(@Param("servicioId") Long servicioId);

}
