package pe.edu.upeu.sysflex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upeu.sysflex.entity.TipoPago;

import java.util.List;

@Repository
public interface TipoPagoRepository extends JpaRepository<TipoPago, Long> {
    List<TipoPago> findAllByOrderByTipo();
}
