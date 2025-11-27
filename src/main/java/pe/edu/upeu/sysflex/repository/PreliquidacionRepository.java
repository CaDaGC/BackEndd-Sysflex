package pe.edu.upeu.sysflex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upeu.sysflex.entity.Preliquidacion;

import java.util.List;

@Repository
public interface PreliquidacionRepository extends JpaRepository<Preliquidacion, Long> {
    List<Preliquidacion> findByServicioVehiculoId(Long servicioVehiculoId);

    List<Preliquidacion> findByServicioVehiculoServicioId(Long servicioId);

    @Query("SELECT COUNT(p) FROM Preliquidacion p WHERE p.servicioVehiculo.servicio.id = :servicioId")
    int countByServicioId(@Param("servicioId") Long servicioId);

    boolean existsByServicioVehiculoId(Long servicioVehiculoId);
}
