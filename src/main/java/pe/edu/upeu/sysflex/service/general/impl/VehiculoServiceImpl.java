package pe.edu.upeu.sysflex.service.general.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.upeu.sysflex.entity.Vehiculo;
import pe.edu.upeu.sysflex.repository.VehiculoRepository;
import pe.edu.upeu.sysflex.service.general.service.VehiculoService;

import java.util.List;
import java.util.Optional;

@Service
public class VehiculoServiceImpl implements VehiculoService {
    private final VehiculoRepository vehiculoRepository;

    public VehiculoServiceImpl(VehiculoRepository vehiculoRepository) {
        this.vehiculoRepository = vehiculoRepository;
    }

    @Override
    public List<Vehiculo> getVehiculosDisponibles() {
        try {
            return vehiculoRepository.findVehiculosDisponibles();
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener vehículos disponibles: " + e.getMessage());
        }
    }

    @Override
    public Optional<Vehiculo> getVehiculoById(Long id) {
        try {
            return vehiculoRepository.findById(id);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener vehículo: " + e.getMessage());
        }
    }
}
