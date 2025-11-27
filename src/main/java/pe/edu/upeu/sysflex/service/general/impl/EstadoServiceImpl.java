package pe.edu.upeu.sysflex.service.general.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.upeu.sysflex.entity.Estado;
import pe.edu.upeu.sysflex.repository.EstadoRepository;
import pe.edu.upeu.sysflex.service.general.service.EstadoService;

import java.util.Optional;

@Service
public class EstadoServiceImpl implements EstadoService {
    private final EstadoRepository estadoRepository;

    public EstadoServiceImpl(EstadoRepository estadoRepository) {
        this.estadoRepository = estadoRepository;
    }

    @Override
    public Optional<Estado> findByEstado(String estado) {
        try {
            return estadoRepository.findByEstado(estado);
        } catch (Exception e) {
            throw new RuntimeException("Error al buscar estado: " + e.getMessage());
        }
    }
}
