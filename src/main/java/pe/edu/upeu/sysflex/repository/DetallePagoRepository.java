package pe.edu.upeu.sysflex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upeu.sysflex.entity.DetallePago;

import java.util.List;

@Repository
public interface DetallePagoRepository extends JpaRepository<DetallePago, Long> {
    List<DetallePago> findByPagoId(Long pagoId);
    void deleteByPagoId(Long pagoId);
}
