package pe.edu.upeu.sysflex.service.general.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.upeu.sysflex.dto.*;
import pe.edu.upeu.sysflex.entity.*;
import pe.edu.upeu.sysflex.repository.*;
import pe.edu.upeu.sysflex.service.general.service.PreliquidacionService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Service
@Transactional
@RequiredArgsConstructor
public class PreliquidacionServiceImpl implements PreliquidacionService {
    private final PreliquidacionRepository preliquidacionRepository;
    private final ServicioVehiculoRepository servicioVehiculoRepository;
    private final TipoRutaRepository tipoRutaRepository;
    private final PagoRepository pagoRepository;
    private final EstadoRepository estadoRepository;
    private final ServicioRepository servicioRepository;

    @Override
    public PreliquidacionDTO generarPreliquidacion(GenerarPreliquidacionRequest request) {
        try {
            ServicioVehiculo servicioVehiculo = servicioVehiculoRepository.findById(request.getServicioVehiculoId())
                    .orElseThrow(() -> new RuntimeException("Servicio vehículo no encontrado"));

            if (!servicioVehiculo.getEstado().getEstado().equals("FINALIZADO")) {
                throw new RuntimeException("El vehículo debe estar en estado FINALIZADO");
            }

            // Verificar si ya existe preliquidación para este servicio_vehiculo
            List<Preliquidacion> existentes = preliquidacionRepository.findByServicioVehiculoId(servicioVehiculo.getId());
            if (!existentes.isEmpty()) {
                throw new RuntimeException("Ya existe una preliquidación para este vehículo. Use actualizar.");
            }

            TipoRuta tipoRuta = tipoRutaRepository.findById(request.getRutaId())
                    .orElseThrow(() -> new RuntimeException("Tipo de ruta no encontrado"));

            BigDecimal costoBase = tipoRuta.getCosto().multiply(servicioVehiculo.getVolumenT());
            BigDecimal gastoAdicional = request.getGastoAdicional() != null ? request.getGastoAdicional() : BigDecimal.ZERO;
            BigDecimal costoFinal = costoBase.add(gastoAdicional);

            Preliquidacion preliquidacion = new Preliquidacion();
            preliquidacion.setServicioVehiculo(servicioVehiculo);
            preliquidacion.setRuta(tipoRuta);
            preliquidacion.setCostoBase(costoBase);
            preliquidacion.setGastoAdicional(gastoAdicional);
            preliquidacion.setMotivoGa(request.getMotivoGa());
            preliquidacion.setCosto(costoFinal);

            Preliquidacion saved = preliquidacionRepository.save(preliquidacion);
            return convertirADTO(saved);

        } catch (Exception e) {
            throw new RuntimeException("Error al generar preliquidación: " + e.getMessage());
        }
    }

    @Override
    public PreliquidacionDTO actualizarPreliquidacion(Long preliquidacionId, ActualizarPreliquidacionRequest request) {
        try {
            Preliquidacion preliquidacion = preliquidacionRepository.findById(preliquidacionId)
                    .orElseThrow(() -> new RuntimeException("Preliquidación no encontrada"));

            TipoRuta tipoRuta = tipoRutaRepository.findById(request.getRutaId())
                    .orElseThrow(() -> new RuntimeException("Tipo de ruta no encontrado"));

            // Recalcular costos
            BigDecimal costoBase = tipoRuta.getCosto().multiply(preliquidacion.getServicioVehiculo().getVolumenT());
            BigDecimal gastoAdicional = request.getGastoAdicional() != null ? request.getGastoAdicional() : BigDecimal.ZERO;
            BigDecimal costoFinal = costoBase.add(gastoAdicional);

            preliquidacion.setRuta(tipoRuta);
            preliquidacion.setCostoBase(costoBase);
            preliquidacion.setGastoAdicional(gastoAdicional);
            preliquidacion.setMotivoGa(request.getMotivoGa());
            preliquidacion.setCosto(costoFinal);

            Preliquidacion updated = preliquidacionRepository.save(preliquidacion);
            return convertirADTO(updated);

        } catch (Exception e) {
            throw new RuntimeException("Error al actualizar preliquidación: " + e.getMessage());
        }
    }

    @Override
    public void eliminarPreliquidacion(Long preliquidacionId) {
        try {
            Preliquidacion preliquidacion = preliquidacionRepository.findById(preliquidacionId)
                    .orElseThrow(() -> new RuntimeException("Preliquidación no encontrada"));
            preliquidacionRepository.delete(preliquidacion);
        } catch (Exception e) {
            throw new RuntimeException("Error al eliminar preliquidación: " + e.getMessage());
        }
    }

    @Override
    public MontoTotalResponse calcularMontoTotalServicio(CalcularMontoTotalRequest request) {
        try {

            Servicio servicio = servicioRepository.findById(request.getServicioId())
                    .orElseThrow(() -> new RuntimeException("Servicio no encontrado con ID: " + request.getServicioId()));


            List<ServicioVehiculo> serviciosVehiculo = servicioVehiculoRepository.findByServicioId(request.getServicioId());

            if (serviciosVehiculo.isEmpty()) {
                throw new RuntimeException("No se encontraron vehículos para el servicio ID: " + request.getServicioId());
            }

            BigDecimal montoTotal = BigDecimal.ZERO;
            int vehiculosConPreliquidacion = 0;

            for (ServicioVehiculo sv : serviciosVehiculo) {
                List<Preliquidacion> preliquidaciones = preliquidacionRepository.findByServicioVehiculoId(sv.getId());
                if (!preliquidaciones.isEmpty()) {
                    Preliquidacion ultima = preliquidaciones.get(preliquidaciones.size() - 1);
                    montoTotal = montoTotal.add(ultima.getCosto());
                    vehiculosConPreliquidacion++;
                }
            }

            boolean todosConPreliquidacion = vehiculosConPreliquidacion == serviciosVehiculo.size();

            // Actualizar tabla PAGO solo si todos tienen preliquidación
            if (todosConPreliquidacion) {
                Optional<Pago> pagoExistente = pagoRepository.findByServicioId(request.getServicioId());
                Pago pago;

                if (pagoExistente.isPresent()) {
                    pago = pagoExistente.get();
                } else {
                    pago = new Pago();
                    pago.setServicio(servicio);
                    Estado estadoPendiente = estadoRepository.findByEstado("PENDIENTE")
                            .orElseThrow(() -> new RuntimeException("Estado PENDIENTE no encontrado"));
                    pago.setEstado(estadoPendiente);
                }

                pago.setMontoTotal(montoTotal);
                pagoRepository.save(pago);
            }

            String mensaje = todosConPreliquidacion ?
                    "Monto total calculado y guardado correctamente" :
                    "Faltan preliquidaciones para algunos vehículos";

            return new MontoTotalResponse(
                    request.getServicioId(),
                    montoTotal,
                    serviciosVehiculo.size(),
                    vehiculosConPreliquidacion,
                    todosConPreliquidacion,
                    mensaje
            );

        } catch (Exception e) {
            throw new RuntimeException("Error al calcular monto total: " + e.getMessage());
        }
    }

    @Override
    public MontoTotalResponse verificarEstadoPreliquidaciones(Long servicioId) {
        try {

            List<ServicioVehiculo> serviciosVehiculo = servicioVehiculoRepository.findByServicioId(servicioId);

            if (serviciosVehiculo.isEmpty()) {
                throw new RuntimeException("No se encontraron vehículos para el servicio");
            }

            int vehiculosConPreliquidacion = 0;
            BigDecimal montoTotalParcial = BigDecimal.ZERO;

            for (ServicioVehiculo sv : serviciosVehiculo) {
                List<Preliquidacion> preliquidaciones = preliquidacionRepository.findByServicioVehiculoId(sv.getId());
                if (!preliquidaciones.isEmpty()) {
                    Preliquidacion ultima = preliquidaciones.get(preliquidaciones.size() - 1);
                    montoTotalParcial = montoTotalParcial.add(ultima.getCosto());
                    vehiculosConPreliquidacion++;
                }
            }

            boolean todosConPreliquidacion = vehiculosConPreliquidacion == serviciosVehiculo.size();

            return new MontoTotalResponse(
                    servicioId,
                    montoTotalParcial,
                    serviciosVehiculo.size(),
                    vehiculosConPreliquidacion,
                    todosConPreliquidacion,
                    todosConPreliquidacion ? "Todos los vehículos tienen preliquidación" : "Faltan preliquidaciones"
            );

        } catch (Exception e) {
            throw new RuntimeException("Error al verificar estado: " + e.getMessage());
        }
    }

    @Override
    public List<PreliquidacionDTO> getPreliquidacionesByServicioVehiculo(Long servicioVehiculoId) {
        try {
            List<Preliquidacion> preliquidaciones = preliquidacionRepository.findByServicioVehiculoId(servicioVehiculoId);
            List<PreliquidacionDTO> resultado = new ArrayList<>();

            for (Preliquidacion preliq : preliquidaciones) {
                resultado.add(convertirADTO(preliq));
            }
            return resultado;

        } catch (Exception e) {
            throw new RuntimeException("Error al obtener preliquidaciones: " + e.getMessage());
        }
    }

    @Override
    public List<PreliquidacionDTO> getPreliquidacionesByServicio(Long servicioId) {
        try {
            List<Preliquidacion> preliquidaciones = preliquidacionRepository.findByServicioVehiculoServicioId(servicioId);
            List<PreliquidacionDTO> resultado = new ArrayList<>();

            for (Preliquidacion preliq : preliquidaciones) {
                resultado.add(convertirADTO(preliq));
            }
            return resultado;

        } catch (Exception e) {
            throw new RuntimeException("Error al obtener preliquidaciones del servicio: " + e.getMessage());
        }
    }

    @Override
    public List<ServicioVehiculoDTO> getServiciosVehiculoListosParaPreliquidacion() {
        try {
            List<ServicioVehiculo> serviciosFinalizados = servicioVehiculoRepository.findByEstado_Estado("FINALIZADO");
            List<ServicioVehiculoDTO> resultado = new ArrayList<>();

            for (ServicioVehiculo sv : serviciosFinalizados) {
                List<Preliquidacion> preliquidaciones = preliquidacionRepository.findByServicioVehiculoId(sv.getId());
                if (preliquidaciones.isEmpty()) {
                    ServicioVehiculoDTO dto = convertirServicioVehiculoADTO(sv);
                    resultado.add(dto);
                }
            }
            return resultado;

        } catch (Exception e) {
            throw new RuntimeException("Error al obtener servicios listos: " + e.getMessage());
        }
    }

    private PreliquidacionDTO convertirADTO(Preliquidacion preliquidacion) {
        PreliquidacionDTO dto = new PreliquidacionDTO();
        dto.setId(preliquidacion.getId());
        dto.setServicioVehiculoId(preliquidacion.getServicioVehiculo().getId());
        dto.setVehiculoPlaca(preliquidacion.getServicioVehiculo().getVehiculo().getPlaca());
        dto.setRutaId(preliquidacion.getRuta().getId());
        dto.setRutaTipo(preliquidacion.getRuta().getTipo());
        dto.setCostoRuta(preliquidacion.getRuta().getCosto());
        dto.setVolumenT(preliquidacion.getServicioVehiculo().getVolumenT());
        dto.setCostoBase(preliquidacion.getCostoBase());
        dto.setGastoAdicional(preliquidacion.getGastoAdicional());
        dto.setMotivoGa(preliquidacion.getMotivoGa());
        dto.setCosto(preliquidacion.getCosto());
        return dto;
    }

    private ServicioVehiculoDTO convertirServicioVehiculoADTO(ServicioVehiculo servicioVehiculo) {
        ServicioVehiculoDTO dto = new ServicioVehiculoDTO();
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
        return dto;
    }
}
