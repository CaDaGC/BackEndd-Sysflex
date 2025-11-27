package pe.edu.upeu.sysflex.service.general.service;

import pe.edu.upeu.sysflex.entity.Chofer;

import java.util.List;
import java.util.Optional;

public interface ChoferService {
    List<Chofer> getChoferesDisponibles();
    Optional<Chofer> getChoferById(Long id);
}
