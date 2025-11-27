package pe.edu.upeu.sysflex.service.general.service;

import pe.edu.upeu.sysflex.entity.Empresa;

import java.util.List;
import java.util.Optional;

public interface EmpresaService {
    List<Empresa> getAllEmpresas();
    Optional<Empresa> getEmpresaById(Long id);
}
