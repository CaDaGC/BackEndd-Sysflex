package pe.edu.upeu.sysflex.service.general.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.upeu.sysflex.dto.*;
import pe.edu.upeu.sysflex.entity.*;
import pe.edu.upeu.sysflex.repository.*;
import pe.edu.upeu.sysflex.service.general.service.CargaService;
import pe.edu.upeu.sysflex.service.general.service.TiendaService;
import pe.edu.upeu.sysflex.service.general.service.TipoDocumentoService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class CargaServiceImpl implements CargaService {
    private final ServicioVehiculoRepository servicioVehiculoRepository;
    private final DetalleRepository detalleRepository;
    private final DocumentoDetalleRepository documentoDetalleRepository;
    private final TiendaService tiendaService;
    private final TipoDocumentoService tipoDocumentoService;
    private final EstadoRepository estadoRepository;
    private final TipoDocumentoRepository tipoDocumentoRepository;
    private final TiendaRepository tiendaRepository;

    @Override
    public CargaRegistradaDTO registrarCarga(RegistrarCargaRequest request) {
        try {
            // 1. Validar servicio vehículo
            ServicioVehiculo servicioVehiculo = servicioVehiculoRepository.findById(request.getServicioVehiculoId())
                    .orElseThrow(() -> new RuntimeException("Servicio vehículo no encontrado"));

            // 2. Validar que esté en estado ASIGNADO
            if (!servicioVehiculo.getEstado().getEstado().equals("ASIGNADO")) {
                throw new RuntimeException("El vehículo debe estar en estado ASIGNADO para registrar carga");
            }

            // 3. Calcular volumen total
            BigDecimal volumenTotal = request.getDetalles().stream()
                    .map(DetalleCargaRequest::getVolumen)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 4. Validar capacidad del vehículo
            validarCapacidadVehiculo(servicioVehiculo.getVehiculo(), volumenTotal);

            // 5. Obtener estado CARGA_REGISTRADA
            Estado estadoCargaRegistrada = estadoRepository.findByEstado("CARGA_REGISTRADA")
                    .orElseThrow(() -> new RuntimeException("Estado CARGA_REGISTRADA no configurado"));

            Estado estadoPendiente = estadoRepository.findByEstado("PENDIENTE")
                    .orElseThrow(() -> new RuntimeException("Estado PENDIENTE no configurado"));

            // 6. Guardar detalles y documentos
            List<DetalleRegistradoDTO> detallesRegistrados = new ArrayList<>();

            for (DetalleCargaRequest detalleRequest : request.getDetalles()) {
                Detalle detalle = guardarDetalle(detalleRequest, servicioVehiculo, estadoPendiente);
                List<DocumentoRegistradoDTO> documentos = guardarDocumentos(detalleRequest.getDocumentos(), detalle, estadoPendiente);

                DetalleRegistradoDTO detalleDTO = new DetalleRegistradoDTO();
                detalleDTO.setId(detalle.getId());
                detalleDTO.setTiendaId(detalle.getTienda().getId());
                detalleDTO.setTiendaNombre(detalle.getTienda().getRazonSocial());
                detalleDTO.setVolumen(detalle.getVolumen());
                detalleDTO.setDocumentos(documentos);

                detallesRegistrados.add(detalleDTO);
            }

            // 7. Actualizar volumen total y estado del servicio vehículo
            servicioVehiculo.setVolumenT(volumenTotal);
            servicioVehiculo.setEstado(estadoCargaRegistrada);
            servicioVehiculoRepository.save(servicioVehiculo);

            // 8. Preparar respuesta
            CargaRegistradaDTO response = new CargaRegistradaDTO();
            response.setServicioVehiculoId(servicioVehiculo.getId());
            response.setVehiculoPlaca(servicioVehiculo.getVehiculo().getPlaca());
            response.setCapacidadVehiculo(servicioVehiculo.getVehiculo().getCapacidad());
            response.setVolumenTotal(volumenTotal);
            response.setEstadoAnterior("ASIGNADO");
            response.setEstadoNuevo("CARGA_REGISTRADA");
            response.setDetalles(detallesRegistrados);

            return response;

        } catch (Exception e) {
            throw new RuntimeException("Error al registrar carga: " + e.getMessage());
        }
    }

    @Override
    public List<DetalleConDocumentosDTO> listarDetallesPorServicioVehiculo(Long servicioVehiculoId) {
        try {
            // 1. Validar que el servicio vehículo existe
            ServicioVehiculo servicioVehiculo = servicioVehiculoRepository.findById(servicioVehiculoId)
                    .orElseThrow(() -> new RuntimeException("Servicio vehículo no encontrado"));

            // 2. Obtener detalles con todas las relaciones
            List<Detalle> detalles = detalleRepository.findByServicioVehiculoIdWithRelations(servicioVehiculoId);

            // 3. Mapear a DTO
            return detalles.stream()
                    .map(this::mapearDetalleADTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Error al listar detalles: " + e.getMessage());
        }
    }

    private DetalleConDocumentosDTO mapearDetalleADTO(Detalle detalle) {
        DetalleConDocumentosDTO dto = new DetalleConDocumentosDTO();
        dto.setId(detalle.getId());

        if (detalle.getTienda() != null) {
            dto.setTiendaId(detalle.getTienda().getId());
            dto.setTiendaNombre(detalle.getTienda().getRazonSocial());
            dto.setTiendaRuc(detalle.getTienda().getRuc());
            dto.setTiendaTelefono(detalle.getTienda().getTelefono());
            dto.setTiendaDireccion(detalle.getTienda().getDireccion());
        }

        dto.setVolumen(detalle.getVolumen());

        if (detalle.getEstado() != null) {
            dto.setEstadoId(detalle.getEstado().getId());
            dto.setEstadoNombre(detalle.getEstado().getEstado());
        }

        // Mapear documentos del detalle
        if (detalle.getDocumentosDetalle() != null) {
            List<DocumentoDetalleDTO> documentosDTO = detalle.getDocumentosDetalle().stream()
                    .map(this::mapearDocumentoADTO)
                    .collect(Collectors.toList());
            dto.setDocumentos(documentosDTO);
        } else {
            dto.setDocumentos(new ArrayList<>());
        }

        return dto;
    }

    private DocumentoDetalleDTO mapearDocumentoADTO(DocumentoDetalle documento) {
        DocumentoDetalleDTO dto = new DocumentoDetalleDTO();
        dto.setId(documento.getId());

        if (documento.getTipoDocumento() != null) {
            dto.setTipoDocumentoId(documento.getTipoDocumento().getId());
            dto.setTipoDocumentoNombre(documento.getTipoDocumento().getTipo());
        }

        dto.setObservacion(documento.getObservacion());
        dto.setUrl1(documento.getUrl1());
        dto.setUrl2(documento.getUrl2());
        dto.setFecha1(documento.getFecha1());
        dto.setFecha2(documento.getFecha2());

        if (documento.getEstado() != null) {
            dto.setEstadoId(documento.getEstado().getId());
            dto.setEstadoNombre(documento.getEstado().getEstado());
        }

        return dto;
    }

    private void validarCapacidadVehiculo(Vehiculo vehiculo, BigDecimal volumenTotal) {
        if (volumenTotal.compareTo(vehiculo.getCapacidad()) > 0) {
            throw new RuntimeException(
                    "La carga excede la capacidad del vehículo. " +
                            "Capacidad máxima: " + vehiculo.getCapacidad() + " m³, " +
                            "Volumen cargado: " + volumenTotal + " m³"
            );
        }
    }

    private Detalle guardarDetalle(DetalleCargaRequest detalleRequest, ServicioVehiculo servicioVehiculo, Estado estado) {
        try {
            Tienda tienda = tiendaService.getTiendaById(detalleRequest.getTiendaId())
                    .orElseThrow(() -> new RuntimeException("Tienda no encontrada"));

            Detalle detalle = new Detalle();
            detalle.setTienda(tienda);
            detalle.setVolumen(detalleRequest.getVolumen());
            detalle.setServicioVehiculo(servicioVehiculo);
            detalle.setEstado(estado);

            return detalleRepository.save(detalle);
        } catch (Exception e) {
            throw new RuntimeException("Error al guardar detalle: " + e.getMessage());
        }
    }

    private List<DocumentoRegistradoDTO> guardarDocumentos(List<DocumentoRequest> documentosRequest, Detalle detalle, Estado estado) {
        List<DocumentoRegistradoDTO> documentosRegistrados = new ArrayList<>();

        for (DocumentoRequest docRequest : documentosRequest) {
            try {
                TipoDocumento tipoDocumento = tipoDocumentoService.getTipoDocumentoById(docRequest.getTipoDocumentoId())
                        .orElseThrow(() -> new RuntimeException("Tipo de documento no encontrado"));

                DocumentoDetalle documento = new DocumentoDetalle();
                documento.setTipoDocumento(tipoDocumento);
                documento.setObservacion(docRequest.getObservacion());
                documento.setDetalle(detalle);
                documento.setEstado(estado);

                DocumentoDetalle documentoGuardado = documentoDetalleRepository.save(documento);

                DocumentoRegistradoDTO docDTO = new DocumentoRegistradoDTO();
                docDTO.setId(documentoGuardado.getId());
                docDTO.setTipoDocumentoId(tipoDocumento.getId());
                docDTO.setTipoDocumentoNombre(tipoDocumento.getTipo());
                docDTO.setObservacion(documentoGuardado.getObservacion());
                docDTO.setEstado(estado.getEstado());

                documentosRegistrados.add(docDTO);
            } catch (Exception e) {
                throw new RuntimeException("Error al guardar documento: " + e.getMessage());
            }
        }

        return documentosRegistrados;
    }

    @Override
    public ServicioVehiculoDTO actualizarCarga(Long servicioVehiculoId, ActualizarCargaRequest request) {
        try {
            ServicioVehiculo servicioVehiculo = servicioVehiculoRepository.findById(servicioVehiculoId)
                    .orElseThrow(() -> new RuntimeException("Servicio vehículo no encontrado"));

            // Validar que no esté en estado EN_ALMACEN o superior
            if (servicioVehiculo.getEstado().getEstado().equals("EN_ALMACEN") ||
                    servicioVehiculo.getEstado().getEstado().equals("PRE_OK") ||
                    servicioVehiculo.getEstado().getEstado().equals("EN_RUTA") ||
                    servicioVehiculo.getEstado().getEstado().equals("FINALIZADO")) {
                throw new RuntimeException("No se puede editar la carga. El vehículo ya registró entrada al almacén");
            }

            // Eliminar carga anterior
            List<Detalle> detallesExistentes = detalleRepository.findByServicioVehiculoId(servicioVehiculoId);
            for (Detalle detalle : detallesExistentes) {
                documentoDetalleRepository.deleteByDetalleId(detalle.getId());
            }
            detalleRepository.deleteAll(detallesExistentes);

            // Registrar nueva carga
            BigDecimal volumenTotal = BigDecimal.ZERO;
            List<Detalle> nuevosDetalles = new ArrayList<>();

            for (DetalleCargaRequest detalleRequest : request.getDetalles()) {
                Tienda tienda = tiendaRepository.findById(detalleRequest.getTiendaId())
                        .orElseThrow(() -> new RuntimeException("Tienda no encontrada"));

                Detalle detalle = new Detalle();
                detalle.setTienda(tienda);
                detalle.setVolumen(detalleRequest.getVolumen());
                detalle.setServicioVehiculo(servicioVehiculo);
                detalle.setEstado(estadoRepository.findByEstado("REGISTRADO")
                        .orElseThrow(() -> new RuntimeException("Estado REGISTRADO no encontrado")));

                Detalle detalleGuardado = detalleRepository.save(detalle);
                nuevosDetalles.add(detalleGuardado);
                volumenTotal = volumenTotal.add(detalleRequest.getVolumen());

                // Registrar documentos del detalle
                if (detalleRequest.getDocumentos() != null) {
                    for (DocumentoRequest docRequest : detalleRequest.getDocumentos()) {
                        TipoDocumento tipoDocumento = tipoDocumentoRepository.findById(docRequest.getTipoDocumentoId())
                                .orElseThrow(() -> new RuntimeException("Tipo documento no encontrado"));

                        DocumentoDetalle documento = new DocumentoDetalle();
                        documento.setTipoDocumento(tipoDocumento);
                        documento.setObservacion(docRequest.getObservacion());
                        documento.setDetalle(detalleGuardado);
                        documento.setEstado(estadoRepository.findByEstado("PENDIENTE")
                                .orElseThrow(() -> new RuntimeException("Estado PENDIENTE no encontrado")));

                        documentoDetalleRepository.save(documento);
                    }
                }
            }

            // Actualizar volumen total del servicio vehículo
            servicioVehiculo.setVolumenT(volumenTotal);

            // Cambiar estado a CARGA_REGISTRADA
            Estado estadoCargaRegistrada = estadoRepository.findByEstado("CARGA_REGISTRADA")
                    .orElseThrow(() -> new RuntimeException("Estado CARGA_REGISTRADA no encontrado"));
            servicioVehiculo.setEstado(estadoCargaRegistrada);

            ServicioVehiculo updated = servicioVehiculoRepository.save(servicioVehiculo);

            return convertirServicioVehiculoADTO(updated);

        } catch (Exception e) {
            throw new RuntimeException("Error al actualizar carga: " + e.getMessage());
        }
    }

    @Override
    public void eliminarCarga(Long servicioVehiculoId) {
        try {
            ServicioVehiculo servicioVehiculo = servicioVehiculoRepository.findById(servicioVehiculoId)
                    .orElseThrow(() -> new RuntimeException("Servicio vehículo no encontrado"));

            // Validar que no esté en estado EN_ALMACEN o superior
            if (servicioVehiculo.getEstado().getEstado().equals("EN_ALMACEN") ||
                    servicioVehiculo.getEstado().getEstado().equals("PRE_OK") ||
                    servicioVehiculo.getEstado().getEstado().equals("EN_RUTA") ||
                    servicioVehiculo.getEstado().getEstado().equals("FINALIZADO")) {
                throw new RuntimeException("No se puede eliminar la carga. El vehículo ya registró entrada al almacén");
            }

            // Eliminar carga
            List<Detalle> detalles = detalleRepository.findByServicioVehiculoId(servicioVehiculoId);
            for (Detalle detalle : detalles) {
                documentoDetalleRepository.deleteByDetalleId(detalle.getId());
            }
            detalleRepository.deleteAll(detalles);

            // Resetear volumen total y estado
            servicioVehiculo.setVolumenT(BigDecimal.ZERO);
            Estado estadoAsignado = estadoRepository.findByEstado("ASIGNADO")
                    .orElseThrow(() -> new RuntimeException("Estado ASIGNADO no encontrado"));
            servicioVehiculo.setEstado(estadoAsignado);

            servicioVehiculoRepository.save(servicioVehiculo);

        } catch (Exception e) {
            throw new RuntimeException("Error al eliminar carga: " + e.getMessage());
        }
    }

    @Override
    public ServicioVehiculoDTO getCargaByServicioVehiculoId(Long servicioVehiculoId) {
        try {
            ServicioVehiculo servicioVehiculo = servicioVehiculoRepository.findById(servicioVehiculoId)
                    .orElseThrow(() -> new RuntimeException("Servicio vehículo no encontrado"));
            return convertirServicioVehiculoADTO(servicioVehiculo);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener carga: " + e.getMessage());
        }
    }

    private ServicioVehiculoDTO convertirServicioVehiculoADTO(ServicioVehiculo servicioVehiculo) {
        try {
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

        } catch (Exception e) {
            throw new RuntimeException("Error al convertir servicio vehículo a DTO: " + e.getMessage());
        }
    }
}
