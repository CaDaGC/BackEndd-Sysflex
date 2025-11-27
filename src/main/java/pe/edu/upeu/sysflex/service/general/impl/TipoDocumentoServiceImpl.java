package pe.edu.upeu.sysflex.service.general.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.upeu.sysflex.entity.TipoDocumento;
import pe.edu.upeu.sysflex.repository.TipoDocumentoRepository;
import pe.edu.upeu.sysflex.service.general.service.TipoDocumentoService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TipoDocumentoServiceImpl implements TipoDocumentoService {
    private final TipoDocumentoRepository tipoDocumentoRepository;

    @Override
    public List<TipoDocumento> getAllTiposDocumento() {
        try {
            return tipoDocumentoRepository.findAll();
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener tipos de documento: " + e.getMessage());
        }
    }

    @Override
    public Optional<TipoDocumento> getTipoDocumentoById(Long id) {
        try {
            return tipoDocumentoRepository.findById(id);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener tipo de documento: " + e.getMessage());
        }
    }
}
