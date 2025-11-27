package pe.edu.upeu.sysflex.service.general.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.upeu.sysflex.dto.DetalleInfoDTO;
import pe.edu.upeu.sysflex.dto.FinalizarEntregasRequest;
import pe.edu.upeu.sysflex.dto.ServicioVehiculoFinalizadoDTO;
import pe.edu.upeu.sysflex.dto.VerificacionDetallesResponse;
import pe.edu.upeu.sysflex.entity.*;
import pe.edu.upeu.sysflex.repository.*;
import pe.edu.upeu.sysflex.service.general.service.FinalizarEntregasService;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class FinalizarEntregasServiceImpl implements FinalizarEntregasService {

    private final ServicioVehiculoRepository servicioVehiculoRepository;
    private final DetalleRepository detalleRepository;
    private final EstadoRepository estadoRepository;
    private final VehiculoRepository vehiculoRepository;
    private final ChoferRepository choferRepository;

    @Override
    public ServicioVehiculoFinalizadoDTO finalizarEntregas(FinalizarEntregasRequest request) {
        try {
            ServicioVehiculo servicioVehiculo = servicioVehiculoRepository.findById(request.getServicioVehiculoId())
                    .orElseThrow(() -> new RuntimeException("Servicio vehículo no encontrado"));

            if (!servicioVehiculo.getEstado().getEstado().equals("EN_RUTA")) {
                throw new RuntimeException("El vehículo debe estar en estado EN_RUTA para finalizar entregas");
            }

            if (!verificarDetallesEntregados(servicioVehiculo.getId())) {
                throw new RuntimeException("No se puede finalizar entregas. No todos los detalles están ENTREGADOS");
            }

            Estado estadoFinalizado = estadoRepository.findByEstado("FINALIZADO")
                    .orElseThrow(() -> new RuntimeException("Estado FINALIZADO no encontrado"));

            Estado estadoDisponible = estadoRepository.findByEstado("DISPONIBLE")
                    .orElseThrow(() -> new RuntimeException("Estado DISPONIBLE no encontrado"));


            Vehiculo vehiculo = servicioVehiculo.getVehiculo();
            vehiculo.setEstado(estadoDisponible);
            vehiculoRepository.save(vehiculo);

            // Actualizar estado del chofer
            Chofer chofer = servicioVehiculo.getChofer();
            chofer.setEstado(estadoDisponible);
            choferRepository.save(chofer);

            // Actualizar estado del servicio vehículo
            servicioVehiculo.setEstado(estadoFinalizado);
            ServicioVehiculo updated = servicioVehiculoRepository.save(servicioVehiculo);

            return construirFinalizadoDTO(updated);

        } catch (Exception e) {
            throw new RuntimeException("Error al finalizar entregas: " + e.getMessage());
        }
    }

    @Override
    public boolean verificarDetallesEntregados(Long servicioVehiculoId) {
        try {
            List<Detalle> detalles = detalleRepository.findByServicioVehiculoId(servicioVehiculoId);

            if (detalles.isEmpty()) {
                return false;
            }

            for (Detalle detalle : detalles) {
                if (!detalle.getEstado().getEstado().equals("ENTREGADO")) {
                    return false;
                }
            }
            return true;

        } catch (Exception e) {
            throw new RuntimeException("Error al verificar detalles: " + e.getMessage());
        }
    }

    @Override
    public List<ServicioVehiculoFinalizadoDTO> getServiciosVehiculoListosParaFinalizar() {
        try {
            List<ServicioVehiculo> serviciosEnRuta = servicioVehiculoRepository.findByEstado_Estado("EN_RUTA");
            List<ServicioVehiculoFinalizadoDTO> resultado = new ArrayList<>();

            for (ServicioVehiculo servicioVehiculo : serviciosEnRuta) {
                if (verificarDetallesEntregados(servicioVehiculo.getId())) {
                    ServicioVehiculoFinalizadoDTO dto = construirFinalizadoDTO(servicioVehiculo);
                    resultado.add(dto);
                }
            }
            return resultado;

        } catch (Exception e) {
            throw new RuntimeException("Error al obtener servicios listos: " + e.getMessage());
        }
    }

    @Override
    public VerificacionDetallesResponse verificarEstadoDetalles(Long servicioVehiculoId) {
        try {
            List<Detalle> detalles = detalleRepository.findByServicioVehiculoId(servicioVehiculoId);

            if (detalles.isEmpty()) {
                throw new RuntimeException("No se encontraron detalles");
            }

            int detallesEntregados = 0;
            List<DetalleInfoDTO> detallesDTO = new ArrayList<>();

            for (Detalle detalle : detalles) {
                boolean entregado = detalle.getEstado().getEstado().equals("ENTREGADO");
                if (entregado) {
                    detallesEntregados++;
                }

                DetalleInfoDTO detalleDTO = new DetalleInfoDTO();
                detalleDTO.setId(detalle.getId());
                detalleDTO.setTiendaId(detalle.getTienda().getId());
                detalleDTO.setTiendaRazonSocial(detalle.getTienda().getRazonSocial());
                detalleDTO.setVolumen(detalle.getVolumen());
                detalleDTO.setEstadoId(detalle.getEstado().getId());
                detalleDTO.setEstadoNombre(detalle.getEstado().getEstado());
                detallesDTO.add(detalleDTO);
            }

            VerificacionDetallesResponse response = new VerificacionDetallesResponse();
            response.setServicioVehiculoId(servicioVehiculoId);
            response.setTotalDetalles(detalles.size());
            response.setDetallesEntregados(detallesEntregados);
            response.setTodosEntregados(detallesEntregados == detalles.size());
            response.setDetalles(detallesDTO);

            return response;

        } catch (Exception e) {
            throw new RuntimeException("Error al verificar estado detalles: " + e.getMessage());
        }
    }

    private ServicioVehiculoFinalizadoDTO construirFinalizadoDTO(ServicioVehiculo servicioVehiculo) {
        try {
            List<Detalle> detalles = detalleRepository.findByServicioVehiculoId(servicioVehiculo.getId());
            int detallesEntregados = 0;

            for (Detalle detalle : detalles) {
                if (detalle.getEstado().getEstado().equals("ENTREGADO")) {
                    detallesEntregados++;
                }
            }

            ServicioVehiculoFinalizadoDTO dto = new ServicioVehiculoFinalizadoDTO();
            dto.setId(servicioVehiculo.getId());
            dto.setServicioId(servicioVehiculo.getServicio().getId());
            dto.setVehiculoId(servicioVehiculo.getVehiculo().getId());
            dto.setVehiculoPlaca(servicioVehiculo.getVehiculo().getPlaca());
            dto.setChoferId(servicioVehiculo.getChofer().getId());
            dto.setChoferNombreCompleto(servicioVehiculo.getChofer().getNombres() + " " + servicioVehiculo.getChofer().getApellidos());
            dto.setAlmacenId(servicioVehiculo.getAlmacen().getId());
            dto.setAlmacenNombre(servicioVehiculo.getAlmacen().getNombre());
            dto.setVolumenT(servicioVehiculo.getVolumenT());
            dto.setEstadoId(servicioVehiculo.getEstado().getId());
            dto.setEstadoNombre(servicioVehiculo.getEstado().getEstado());
            dto.setTodosDetallesEntregados(verificarDetallesEntregados(servicioVehiculo.getId()));
            dto.setTotalDetalles(detalles.size());
            dto.setDetallesEntregados(detallesEntregados);

            return dto;

        } catch (Exception e) {
            throw new RuntimeException("Error al construir DTO: " + e.getMessage());
        }
    }
}
