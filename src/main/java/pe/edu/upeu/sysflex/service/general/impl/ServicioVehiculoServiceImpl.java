package pe.edu.upeu.sysflex.service.general.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.upeu.sysflex.dto.RegistroAlmacenRequest;
import pe.edu.upeu.sysflex.dto.RegistroAlmacenResponseDTO;
import pe.edu.upeu.sysflex.entity.Estado;
import pe.edu.upeu.sysflex.entity.ServicioVehiculo;
import pe.edu.upeu.sysflex.repository.EstadoRepository;
import pe.edu.upeu.sysflex.repository.ServicioVehiculoRepository;
import pe.edu.upeu.sysflex.service.general.service.ServicioVehiculoService;

import java.time.LocalDateTime;

@Service
@Transactional
@RequiredArgsConstructor

public class ServicioVehiculoServiceImpl implements ServicioVehiculoService {
    private final ServicioVehiculoRepository servicioVehiculoRepository;
    private final EstadoRepository estadoRepository;


    @Override
    public RegistroAlmacenResponseDTO registrarEntradaAlmacen(RegistroAlmacenRequest request) {
        try {
            ServicioVehiculo servicioVehiculo = servicioVehiculoRepository.findById(request.getServicioVehiculoId())
                    .orElseThrow(() -> new RuntimeException("Servicio vehículo no encontrado"));

            if (!servicioVehiculo.getEstado().getEstado().equals("CARGA_REGISTRADA")) {
                throw new RuntimeException("El vehículo debe estar en estado CARGA_REGISTRADA para registrar entrada al almacén");
            }

            Estado estadoEnAlmacen = estadoRepository.findByEstado("EN_ALMACEN")
                    .orElseThrow(() -> new RuntimeException("Estado EN_ALMACEN no configurado"));

            String estadoAnterior = servicioVehiculo.getEstado().getEstado();
            servicioVehiculo.setHoraLlegada(LocalDateTime.now());
            servicioVehiculo.setEstado(estadoEnAlmacen);
            servicioVehiculoRepository.save(servicioVehiculo);

            return construirRespuesta(servicioVehiculo, "ENTRADA", estadoAnterior, "EN_ALMACEN");

        } catch (Exception e) {
            throw new RuntimeException("Error al registrar entrada al almacén: " + e.getMessage());
        }
    }

    @Override
    public RegistroAlmacenResponseDTO registrarSalidaAlmacen(RegistroAlmacenRequest request) {
        try {
            ServicioVehiculo servicioVehiculo = servicioVehiculoRepository.findById(request.getServicioVehiculoId())
                    .orElseThrow(() -> new RuntimeException("Servicio vehículo no encontrado"));

            if (!servicioVehiculo.getEstado().getEstado().equals("PRE_OK")) {
                throw new RuntimeException("El vehículo debe estar en estado PRE_OK para registrar salida del almacén");
            }

            Estado estadoEnRuta = estadoRepository.findByEstado("EN_RUTA")
                    .orElseThrow(() -> new RuntimeException("Estado EN_RUTA no configurado"));

            String estadoAnterior = servicioVehiculo.getEstado().getEstado();
            servicioVehiculo.setHoraSalida(LocalDateTime.now());
            servicioVehiculo.setEstado(estadoEnRuta);
            servicioVehiculoRepository.save(servicioVehiculo);

            return construirRespuesta(servicioVehiculo, "SALIDA", estadoAnterior, "EN_RUTA");

        } catch (Exception e) {
            throw new RuntimeException("Error al registrar salida del almacén: " + e.getMessage());
        }
    }

    private RegistroAlmacenResponseDTO construirRespuesta(ServicioVehiculo servicioVehiculo, String tipoRegistro,
                                                          String estadoAnterior, String estadoNuevo) {
        RegistroAlmacenResponseDTO response = new RegistroAlmacenResponseDTO();
        response.setServicioVehiculoId(servicioVehiculo.getId());
        response.setVehiculoPlaca(servicioVehiculo.getVehiculo().getPlaca());
        response.setTipoRegistro(tipoRegistro);
        response.setEstadoAnterior(estadoAnterior);
        response.setEstadoNuevo(estadoNuevo);

        if (tipoRegistro.equals("ENTRADA")) {
            response.setFechaHora(servicioVehiculo.getHoraLlegada());
            response.setMensaje("Entrada al almacén registrada correctamente");
        } else {
            response.setFechaHora(servicioVehiculo.getHoraSalida());
            response.setMensaje("Salida del almacén registrada correctamente");
        }

        return response;
    }
}
