package pe.edu.upeu.sysflex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.upeu.sysflex.entity.Estado;
import pe.edu.upeu.sysflex.entity.Vehiculo;

import java.util.List;

@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {
    List<Vehiculo> findByEstado(Estado estado);
    @Query("SELECT v FROM Vehiculo v WHERE v.estado.estado = 'DISPONIBLE'")
    List<Vehiculo> findVehiculosDisponibles();
}
