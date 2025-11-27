package pe.edu.upeu.sysflex.service.general.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.upeu.sysflex.entity.Almacen;
import pe.edu.upeu.sysflex.repository.AlmacenRepository;
import pe.edu.upeu.sysflex.service.general.service.AlmacenService;

import java.util.List;
import java.util.Optional;

@Service
public class AlmacenServiceImpl implements AlmacenService {
    private final AlmacenRepository almacenRepository;

    public AlmacenServiceImpl(AlmacenRepository almacenRepository) {
        this.almacenRepository = almacenRepository;
    }

    @Override
    public List<Almacen> getAllAlmacenes() {
        try {
            return almacenRepository.findAll();
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener almacenes: " + e.getMessage());
        }
    }

    @Override
    public Optional<Almacen> getAlmacenById(Long id) {
        try {
            return almacenRepository.findById(id);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener almacén: " + e.getMessage());
        }
    }
}
