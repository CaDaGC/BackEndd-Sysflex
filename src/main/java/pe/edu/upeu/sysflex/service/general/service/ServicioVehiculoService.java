package pe.edu.upeu.sysflex.service.general.service;

import pe.edu.upeu.sysflex.dto.RegistroAlmacenRequest;
import pe.edu.upeu.sysflex.dto.RegistroAlmacenResponseDTO;

public interface ServicioVehiculoService {
    RegistroAlmacenResponseDTO registrarEntradaAlmacen(RegistroAlmacenRequest request);
    RegistroAlmacenResponseDTO registrarSalidaAlmacen(RegistroAlmacenRequest request);
}
