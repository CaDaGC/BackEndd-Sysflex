package pe.edu.upeu.sysflex.service.general.service;

import pe.edu.upeu.sysflex.dto.*;

import java.util.List;

public interface PreliquidacionService {
    PreliquidacionDTO generarPreliquidacion(GenerarPreliquidacionRequest request);
    PreliquidacionDTO actualizarPreliquidacion(Long preliquidacionId, ActualizarPreliquidacionRequest request);
    void eliminarPreliquidacion(Long preliquidacionId);
    MontoTotalResponse calcularMontoTotalServicio(CalcularMontoTotalRequest request);
    List<PreliquidacionDTO> getPreliquidacionesByServicioVehiculo(Long servicioVehiculoId);
    List<PreliquidacionDTO> getPreliquidacionesByServicio(Long servicioId);
    List<ServicioVehiculoDTO> getServiciosVehiculoListosParaPreliquidacion();
    MontoTotalResponse verificarEstadoPreliquidaciones(Long servicioId);

}
