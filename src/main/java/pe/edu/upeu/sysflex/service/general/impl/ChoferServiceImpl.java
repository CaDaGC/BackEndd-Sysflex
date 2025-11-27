package pe.edu.upeu.sysflex.service.general.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.upeu.sysflex.entity.Chofer;
import pe.edu.upeu.sysflex.repository.ChoferRepository;
import pe.edu.upeu.sysflex.service.general.service.ChoferService;

import java.util.List;
import java.util.Optional;

@Service
public class ChoferServiceImpl implements ChoferService {

    private final ChoferRepository choferRepository;

    public ChoferServiceImpl(ChoferRepository choferRepository) {
        this.choferRepository = choferRepository;
    }

    @Override
    public List<Chofer> getChoferesDisponibles() {
        try {
            return choferRepository.findChoferesDisponibles();
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener choferes disponibles: " + e.getMessage());
        }
    }

    @Override
    public Optional<Chofer> getChoferById(Long id) {
        try {
            return choferRepository.findById(id);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener chofer: " + e.getMessage());
        }
    }
}
