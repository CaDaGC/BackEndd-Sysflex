package pe.edu.upeu.sysflex.service.general.service;

import pe.edu.upeu.sysflex.dto.*;

import java.util.List;

public interface CargaService {
    CargaRegistradaDTO registrarCarga(RegistrarCargaRequest request);
    List<DetalleConDocumentosDTO> listarDetallesPorServicioVehiculo(Long servicioVehiculoId);

    ServicioVehiculoDTO actualizarCarga(Long servicioVehiculoId, ActualizarCargaRequest request);
    void eliminarCarga(Long servicioVehiculoId);
    ServicioVehiculoDTO getCargaByServicioVehiculoId(Long servicioVehiculoId);
}
