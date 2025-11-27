package pe.edu.upeu.sysflex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upeu.sysflex.entity.Detalle;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface DetalleRepository extends JpaRepository<Detalle, Long> {
    List<Detalle> findByServicioVehiculoId(Long servicioVehiculoId);

    @Query("SELECT SUM(d.volumen) FROM Detalle d WHERE d.servicioVehiculo.id = :servicioVehiculoId")
    BigDecimal sumVolumenByServicioVehiculoId(@Param("servicioVehiculoId") Long servicioVehiculoId);

    @Query("SELECT d FROM Detalle d " +
            "LEFT JOIN FETCH d.tienda " +
            "LEFT JOIN FETCH d.estado " +
            "LEFT JOIN FETCH d.documentosDetalle dd " +
            "LEFT JOIN FETCH dd.tipoDocumento " +
            "LEFT JOIN FETCH dd.estado " +
            "WHERE d.servicioVehiculo.id = :servicioVehiculoId")
    List<Detalle> findByServicioVehiculoIdWithRelations(@Param("servicioVehiculoId") Long servicioVehiculoId);
}
