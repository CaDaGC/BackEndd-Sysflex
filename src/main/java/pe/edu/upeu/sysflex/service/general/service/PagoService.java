package pe.edu.upeu.sysflex.service.general.service;

import pe.edu.upeu.sysflex.dto.ActualizarPagoRequest;
import pe.edu.upeu.sysflex.dto.PagoDTO;
import pe.edu.upeu.sysflex.dto.RegistrarPagoRequest;

import java.util.List;

public interface PagoService {
    PagoDTO registrarPago(RegistrarPagoRequest request);
    PagoDTO actualizarPago(Long pagoId, ActualizarPagoRequest request);
    PagoDTO getPagoByServicioId(Long servicioId);
    PagoDTO getPagoById(Long pagoId);
    List<PagoDTO> getAllPagos();
    List<PagoDTO> getPagosByEstado(String estado);
    boolean verificarPreliquidacionesCompletas(Long servicioId);
}
