package pe.edu.upeu.sysflex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upeu.sysflex.entity.DocumentoDetalle;

import java.util.List;

@Repository
public interface DocumentoDetalleRepository extends JpaRepository<DocumentoDetalle, Long> {
    List<DocumentoDetalle> findByDetalleId(Long detalleId);

    @Modifying
    @Query("DELETE FROM DocumentoDetalle dd WHERE dd.detalle.id = :detalleId")
    void deleteByDetalleId(@Param("detalleId") Long detalleId);

    List<DocumentoDetalle> findByDetalleServicioVehiculoId(Long servicioVehiculoId);
}
