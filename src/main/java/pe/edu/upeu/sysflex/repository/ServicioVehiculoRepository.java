package pe.edu.upeu.sysflex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upeu.sysflex.entity.Servicio;
import pe.edu.upeu.sysflex.entity.ServicioVehiculo;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ServicioVehiculoRepository extends JpaRepository<ServicioVehiculo, Long> {
    List<ServicioVehiculo> findByServicioId(Long servicioId);

    @Query("SELECT sv FROM ServicioVehiculo sv WHERE sv.vehiculo.id = :vehiculoId AND sv.servicio.fecha = :fecha")
    List<ServicioVehiculo> findVehiculoAsignadoEnFecha(@Param("vehiculoId") Long vehiculoId, @Param("fecha") LocalDate fecha);

    @Query("SELECT sv FROM ServicioVehiculo sv WHERE sv.chofer.id = :choferId AND sv.servicio.fecha = :fecha")
    List<ServicioVehiculo> findChoferAsignadoEnFecha(@Param("choferId") Long choferId, @Param("fecha") LocalDate fecha);

    List<ServicioVehiculo> findByEstado_Estado(String estado);

    @Query("SELECT sv.servicio FROM ServicioVehiculo sv WHERE sv.id = :servicioVehiculoId")
    Optional<Servicio> findServicioByServicioVehiculoId(@Param("servicioVehiculoId") Long servicioVehiculoId);

    @Query("SELECT sv FROM ServicioVehiculo sv WHERE UPPER(sv.vehiculo.placa) LIKE UPPER(CONCAT('%', :placa, '%'))")
    List<ServicioVehiculo> findByVehiculoPlacaContainingIgnoreCase(@Param("placa") String placa);
}
