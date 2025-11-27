package pe.edu.upeu.sysflex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.upeu.sysflex.entity.Chofer;
import pe.edu.upeu.sysflex.entity.Estado;

import java.util.List;

@Repository
public interface ChoferRepository extends JpaRepository<Chofer, Long> {
    @Query("SELECT c FROM Chofer c WHERE c.estado.estado = 'DISPONIBLE'")
    List<Chofer> findChoferesDisponibles();
    List<Chofer> findByEstado(Estado estado);
}
