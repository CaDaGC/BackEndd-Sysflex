package pe.edu.upeu.sysflex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.upeu.sysflex.entity.TipoRuta;

import java.util.List;

@Repository
public interface TipoRutaRepository extends JpaRepository<TipoRuta, Long> {
    @Query("SELECT tr FROM TipoRuta tr ORDER BY tr.tipo")
    List <TipoRuta> findAllOrderByTipo();
}
