package pe.edu.upeu.sysflex.service.general.service;

import pe.edu.upeu.sysflex.entity.Almacen;

import java.util.List;
import java.util.Optional;

public interface AlmacenService {
    List<Almacen> getAllAlmacenes();
    Optional<Almacen> getAlmacenById(Long id);
}
