package pe.edu.upeu.sysflex.service.general.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.upeu.sysflex.dto.*;
import pe.edu.upeu.sysflex.entity.*;
import pe.edu.upeu.sysflex.repository.*;
import pe.edu.upeu.sysflex.service.general.service.PagoService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class PagoServiceImpl implements PagoService {
    private final PagoRepository pagoRepository;
    private final DetallePagoRepository detallePagoRepository;
    private final ServicioRepository servicioRepository;
    private final TipoPagoRepository tipoPagoRepository;
    private final EstadoRepository estadoRepository;
    private final PreliquidacionRepository preliquidacionRepository;
    private final ServicioVehiculoRepository servicioVehiculoRepository;

    @Override
    public PagoDTO registrarPago(RegistrarPagoRequest request) {
        try {
            // Validar que el servicio existe
            Servicio servicio = servicioRepository.findById(request.getServicioId())
                    .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));

            // Validar que tiene preliquidaciones completas
            if (!verificarPreliquidacionesCompletas(request.getServicioId())) {
                throw new RuntimeException("No se puede registrar pago. Faltan preliquidaciones para algunos vehículos");
            }

            // Validar tipo de pago
            TipoPago tipoPago = tipoPagoRepository.findById(request.getTipoPagoId())
                    .orElseThrow(() -> new RuntimeException("Tipo de pago no encontrado"));

            // Buscar si ya existe registro en PAGO con monto_total
            Pago pagoExistente = pagoRepository.findByServicioId(request.getServicioId())
                    .orElseThrow(() -> new RuntimeException("No se encontró monto total calculado para este servicio. Ejecute primero el cálculo de preliquidaciones."));

            if (pagoExistente.getMontoTotal() == null) {
                throw new RuntimeException("El servicio no tiene monto total calculado");
            }

            // Validar cantidad de cuotas vs cuotas registradas
            if (request.getCuotas().size() != request.getCantidadCuotas()) {
                throw new RuntimeException("La cantidad de cuotas registradas no coincide con la cantidad especificada");
            }

            // Actualizar el registro existente con datos del pago
            pagoExistente.setTipoPago(tipoPago);
            pagoExistente.setCantidadCuotas(request.getCantidadCuotas());

            // Guardar pago actualizado
            Pago pagoGuardado = pagoRepository.save(pagoExistente);

            // Registrar detalles de pago (cuotas) - EL USUARIO ELIGE FECHA Y ESTADO
            List<DetallePago> detallesPago = new ArrayList<>();
            for (CuotaPagoRequest cuotaRequest : request.getCuotas()) {
                DetallePago detalle = new DetallePago();
                detalle.setPago(pagoGuardado);
                detalle.setNumeroCuota(cuotaRequest.getNumeroCuota());

                // Calcular monto por cuota
                BigDecimal montoCuota = pagoGuardado.getMontoTotal()
                        .divide(BigDecimal.valueOf(request.getCantidadCuotas()), 2, RoundingMode.HALF_UP);
                detalle.setMontoCuota(montoCuota);

                // ✅ FECHA ELEGIDA POR EL USUARIO (no automática)
                detalle.setFechaPago(cuotaRequest.getFechaPago());

                // ✅ ESTADO ELEGIDO POR EL USUARIO
                Estado estadoCuota = estadoRepository.findById(cuotaRequest.getEstadoId())
                        .orElseThrow(() -> new RuntimeException("Estado no encontrado para la cuota"));
                detalle.setEstado(estadoCuota);

                detallesPago.add(detalle);
            }
            detallePagoRepository.saveAll(detallesPago);

            // Actualizar estados
            Estado estadoRegistrado = estadoRepository.findByEstado("REGISTRADO")
                    .orElseThrow(() -> new RuntimeException("Estado REGISTRADO no encontrado"));
            pagoGuardado.setEstado(estadoRegistrado);

            Estado estadoCompletado = estadoRepository.findByEstado("COMPLETADO")
                    .orElseThrow(() -> new RuntimeException("Estado COMPLETADO no encontrado"));
            servicio.setEstado(estadoCompletado);
            servicioRepository.save(servicio);

            return convertirPagoADTO(pagoGuardado);

        } catch (Exception e) {
            throw new RuntimeException("Error al registrar pago: " + e.getMessage());
        }
    }

    @Override
    public PagoDTO actualizarPago(Long pagoId, ActualizarPagoRequest request) {
        try {
            Pago pago = pagoRepository.findById(pagoId)
                    .orElseThrow(() -> new RuntimeException("Pago no encontrado"));

            // Validar tipo de pago
            TipoPago tipoPago = tipoPagoRepository.findById(request.getTipoPagoId())
                    .orElseThrow(() -> new RuntimeException("Tipo de pago no encontrado"));

            // Validar cantidad de cuotas vs cuotas registradas
            if (request.getCuotas().size() != request.getCantidadCuotas()) {
                throw new RuntimeException("La cantidad de cuotas registradas no coincide con la cantidad especificada");
            }

            // Actualizar datos del pago
            pago.setTipoPago(tipoPago);
            pago.setCantidadCuotas(request.getCantidadCuotas());

            Pago pagoActualizado = pagoRepository.save(pago);

            // Eliminar detalles existentes y crear nuevos
            detallePagoRepository.deleteByPagoId(pagoId);

            // Crear nuevos detalles - EL USUARIO ELIGE FECHA Y ESTADO
            List<DetallePago> nuevosDetalles = new ArrayList<>();
            for (CuotaPagoRequest cuotaRequest : request.getCuotas()) {
                DetallePago detalle = new DetallePago();
                detalle.setPago(pagoActualizado);
                detalle.setNumeroCuota(cuotaRequest.getNumeroCuota());

                // Calcular monto por cuota
                BigDecimal montoCuota = pagoActualizado.getMontoTotal()
                        .divide(BigDecimal.valueOf(request.getCantidadCuotas()), 2, RoundingMode.HALF_UP);
                detalle.setMontoCuota(montoCuota);

                // ✅ FECHA ELEGIDA POR EL USUARIO
                detalle.setFechaPago(cuotaRequest.getFechaPago());

                // ✅ ESTADO ELEGIDO POR EL USUARIO
                Estado estadoCuota = estadoRepository.findById(cuotaRequest.getEstadoId())
                        .orElseThrow(() -> new RuntimeException("Estado no encontrado para la cuota"));
                detalle.setEstado(estadoCuota);

                nuevosDetalles.add(detalle);
            }
            detallePagoRepository.saveAll(nuevosDetalles);

            return convertirPagoADTO(pagoActualizado);

        } catch (Exception e) {
            throw new RuntimeException("Error al actualizar pago: " + e.getMessage());
        }
    }

    @Override
    public boolean verificarPreliquidacionesCompletas(Long servicioId) {
        try {
            List<ServicioVehiculo> serviciosVehiculo = servicioVehiculoRepository.findByServicioId(servicioId);

            for (ServicioVehiculo sv : serviciosVehiculo) {
                List<Preliquidacion> preliquidaciones = preliquidacionRepository.findByServicioVehiculoId(sv.getId());
                if (preliquidaciones.isEmpty()) {
                    return false;
                }
            }
            return true;

        } catch (Exception e) {
            throw new RuntimeException("Error al verificar preliquidaciones: " + e.getMessage());
        }
    }

    @Override
    public PagoDTO getPagoByServicioId(Long servicioId) {
        try {
            Pago pago = pagoRepository.findByServicioId(servicioId)
                    .orElseThrow(() -> new RuntimeException("No se encontró pago para este servicio"));
            return convertirPagoADTO(pago);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener pago: " + e.getMessage());
        }
    }

    @Override
    public PagoDTO getPagoById(Long pagoId) {
        try {
            Pago pago = pagoRepository.findById(pagoId)
                    .orElseThrow(() -> new RuntimeException("Pago no encontrado"));
            return convertirPagoADTO(pago);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener pago: " + e.getMessage());
        }
    }

    @Override
    public List<PagoDTO> getAllPagos() {
        try {
            List<Pago> pagos = pagoRepository.findAll();
            List<PagoDTO> resultado = new ArrayList<>();
            for (Pago pago : pagos) {
                resultado.add(convertirPagoADTO(pago));
            }
            return resultado;
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener pagos: " + e.getMessage());
        }
    }

    @Override
    public List<PagoDTO> getPagosByEstado(String estado) {
        try {
            List<Pago> pagos = pagoRepository.findByEstado_Estado(estado);
            List<PagoDTO> resultado = new ArrayList<>();
            for (Pago pago : pagos) {
                resultado.add(convertirPagoADTO(pago));
            }
            return resultado;
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener pagos por estado: " + e.getMessage());
        }
    }

    private PagoDTO convertirPagoADTO(Pago pago) {
        PagoDTO dto = new PagoDTO();
        dto.setId(pago.getId());
        dto.setServicioId(pago.getServicio().getId());
        dto.setServicioCodigo(pago.getServicio().getCodigo());
        dto.setServicioFecha(pago.getServicio().getFecha());
        dto.setTipoPagoId(pago.getTipoPago() != null ? pago.getTipoPago().getId() : null);
        dto.setTipoPagoNombre(pago.getTipoPago() != null ? pago.getTipoPago().getTipo() : null);
        dto.setMontoTotal(pago.getMontoTotal());
        dto.setCantidadCuotas(pago.getCantidadCuotas());
        dto.setEstadoId(pago.getEstado() != null ? pago.getEstado().getId() : null);
        dto.setEstadoNombre(pago.getEstado() != null ? pago.getEstado().getEstado() : null);

        // Obtener detalles de pago
        List<DetallePago> detalles = detallePagoRepository.findByPagoId(pago.getId());
        List<DetallePagoDTO> detallesDTO = new ArrayList<>();
        for (DetallePago detalle : detalles) {
            DetallePagoDTO detalleDTO = new DetallePagoDTO();
            detalleDTO.setId(detalle.getId());
            detalleDTO.setNumeroCuota(detalle.getNumeroCuota());
            detalleDTO.setMontoCuota(detalle.getMontoCuota());
            detalleDTO.setFechaPago(detalle.getFechaPago());
            detalleDTO.setEstadoId(detalle.getEstado().getId());
            detalleDTO.setEstadoNombre(detalle.getEstado().getEstado());
            detallesDTO.add(detalleDTO);
        }
        dto.setDetallePagos(detallesDTO);

        return dto;
    }
}
