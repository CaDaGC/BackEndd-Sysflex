package pe.edu.upeu.sysflex.service.general.service;

import pe.edu.upeu.sysflex.entity.Estado;

import java.util.Optional;

public interface EstadoService {
    Optional<Estado> findByEstado(String estado);
}
