package pe.edu.upeu.sysflex.service.general.service;

import pe.edu.upeu.sysflex.entity.Tienda;

import java.util.List;
import java.util.Optional;

public interface TiendaService {
    List<Tienda> getAllTiendas();
    Optional<Tienda> getTiendaById(Long id);
}
