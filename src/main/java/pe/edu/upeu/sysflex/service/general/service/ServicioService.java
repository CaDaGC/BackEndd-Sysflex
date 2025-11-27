package pe.edu.upeu.sysflex.service.general.service;

import pe.edu.upeu.sysflex.dto.ActualizarServicioRequest;
import pe.edu.upeu.sysflex.dto.CrearServicioRequest;
import pe.edu.upeu.sysflex.dto.ServicioDTO;

import java.util.List;
import java.util.Optional;

public interface ServicioService {
    ServicioDTO crearServicio(CrearServicioRequest request);
    List<ServicioDTO> getAllServicios();
    Optional<ServicioDTO> getServicioById(Long id);

    ServicioDTO actualizarServicio(Long servicioId, ActualizarServicioRequest request);
    void eliminarServicio(Long servicioId);
    ServicioDTO getServicioByCodigo(String codigo);

    List<ServicioDTO> buscarServiciosByCodigo(String codigo);
    List<ServicioDTO> buscarServiciosByPlacaVehiculo(String placa);
}
