package pe.edu.upeu.sysflex.service.general.service;

import pe.edu.upeu.sysflex.entity.TipoDocumento;

import java.util.List;
import java.util.Optional;

public interface TipoDocumentoService {
    List<TipoDocumento> getAllTiposDocumento();
    Optional<TipoDocumento> getTipoDocumentoById(Long id);
}
