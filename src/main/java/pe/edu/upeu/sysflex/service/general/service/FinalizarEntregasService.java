package pe.edu.upeu.sysflex.service.general.service;

import pe.edu.upeu.sysflex.dto.FinalizarEntregasRequest;
import pe.edu.upeu.sysflex.dto.ServicioVehiculoFinalizadoDTO;
import pe.edu.upeu.sysflex.dto.VerificacionDetallesResponse;

import java.util.List;

public interface FinalizarEntregasService {
    ServicioVehiculoFinalizadoDTO finalizarEntregas(FinalizarEntregasRequest request);
    boolean verificarDetallesEntregados(Long servicioVehiculoId);
    List<ServicioVehiculoFinalizadoDTO> getServiciosVehiculoListosParaFinalizar();
    VerificacionDetallesResponse verificarEstadoDetalles(Long servicioVehiculoId);
}
