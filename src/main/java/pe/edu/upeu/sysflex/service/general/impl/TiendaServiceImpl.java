package pe.edu.upeu.sysflex.service.general.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.upeu.sysflex.entity.Tienda;
import pe.edu.upeu.sysflex.repository.TiendaRepository;
import pe.edu.upeu.sysflex.service.general.service.TiendaService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TiendaServiceImpl implements TiendaService {
    private final TiendaRepository tiendaRepository;

    @Override
    public List<Tienda> getAllTiendas() {
        try {
            return tiendaRepository.findAll();
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener tiendas: " + e.getMessage());
        }
    }

    @Override
    public Optional<Tienda> getTiendaById(Long id) {
        try {
            return tiendaRepository.findById(id);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener tienda: " + e.getMessage());
        }
    }
}
