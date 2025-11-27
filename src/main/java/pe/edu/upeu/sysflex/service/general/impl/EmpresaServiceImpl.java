package pe.edu.upeu.sysflex.service.general.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.upeu.sysflex.entity.Empresa;
import pe.edu.upeu.sysflex.repository.EmpresaRepository;
import pe.edu.upeu.sysflex.service.general.service.EmpresaService;

import java.util.List;
import java.util.Optional;

@Service
public class EmpresaServiceImpl implements EmpresaService {
    private final EmpresaRepository empresaRepository;

    public EmpresaServiceImpl(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    @Override
    public List<Empresa> getAllEmpresas() {
        try {
            return empresaRepository.findAll();
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener empresas: " + e.getMessage());
        }
    }

    @Override
    public Optional<Empresa> getEmpresaById(Long id) {
        try {
            return empresaRepository.findById(id);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener empresa: " + e.getMessage());
        }
    }
}
