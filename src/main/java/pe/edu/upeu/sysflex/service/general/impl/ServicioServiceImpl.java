package pe.edu.upeu.sysflex.service.general.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.upeu.sysflex.dto.*;
import pe.edu.upeu.sysflex.entity.*;
import pe.edu.upeu.sysflex.mapper.ServicioMapper;
import pe.edu.upeu.sysflex.repository.*;
import pe.edu.upeu.sysflex.service.general.service.*;

import java.time.LocalDate;
import java.util.*;

@Service
@Transactional
@RequiredArgsConstructor
public class ServicioServiceImpl implements ServicioService {
    private final ServicioRepository servicioRepository;
    private final ServicioVehiculoRepository servicioVehiculoRepository;
    private final EmpresaService empresaService;
    private final EmpresaRepository empresaRepository;
    private final VehiculoService vehiculoService;
    private final ChoferService choferService;
    private final AlmacenService almacenService;
    private final AlmacenRepository almacenRepository;
    private final EstadoRepository estadoRepository;
    private final VehiculoRepository vehiculoRepository;
    private final ChoferRepository choferRepository;
    private final ServicioMapper servicioMapper;

    @Override
    public ServicioDTO crearServicio(CrearServicioRequest request) {
        try {
            // 1. Validar empresa
            Empresa empresa = empresaService.getEmpresaById(request.getEmpresaId())
                    .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

            // 2. Obtener estados
            Estado estadoRegistrado = estadoRepository.findByEstado("REGISTRADO")
                    .orElseThrow(() -> new RuntimeException("Estado REGISTRADO no configurado"));
            Estado estadoOcupado = estadoRepository.findByEstado("OCUPADO")
                    .orElseThrow(() -> new RuntimeException("Estado OCUPADO no configurado"));
            Estado estadoAsignado = estadoRepository.findByEstado("ASIGNADO")
                    .orElseThrow(() -> new RuntimeException("Estado ASIGNADO no configurado"));

            // 3. Generar código automático
            String codigo = generarCodigoServicio();

            // 4. Crear servicio
            Servicio servicio = new Servicio();
            servicio.setCodigo(codigo);
            servicio.setEmpresa(empresa);
            servicio.setEstado(estadoRegistrado);
            servicio.setFecha(request.getFecha());

            // 5. Guardar servicio
            Servicio servicioGuardado = servicioRepository.save(servicio);

            // 6. Asignar vehículos
            for (VehiculoAsignacionRequest asignacion : request.getVehiculosAsignados()) {
                asignarVehiculo(asignacion, servicioGuardado, estadoAsignado, estadoOcupado, request.getFecha());
            }

            return servicioMapper.toDto(servicioGuardado);

        } catch (Exception e) {
            throw new RuntimeException("Error al crear servicio: " + e.getMessage());
        }
    }

    private String generarCodigoServicio() {
        try {
            String ultimoCodigo = servicioRepository.findMaxCodigo();
            if (ultimoCodigo == null) {
                return "SE001";
            }

            String numeroStr = ultimoCodigo.substring(2);
            int numero = Integer.parseInt(numeroStr) + 1;
            return String.format("SE%03d", numero);

        } catch (Exception e) {
            throw new RuntimeException("Error al generar código: " + e.getMessage());
        }
    }

    private void asignarVehiculo(VehiculoAsignacionRequest asignacion, Servicio servicio,
                                 Estado estadoAsignado, Estado estadoOcupado, LocalDate fecha) {
        try {
            // Validar vehículo
            Vehiculo vehiculo = vehiculoService.getVehiculoById(asignacion.getVehiculoId())
                    .orElseThrow(() -> new RuntimeException("Vehículo no encontrado"));

            if (!vehiculo.getEstado().getEstado().equals("DISPONIBLE")) {
                throw new RuntimeException("Vehículo no disponible: " + vehiculo.getPlaca());
            }

            // Validar chofer
            Chofer chofer = choferService.getChoferById(asignacion.getChoferId())
                    .orElseThrow(() -> new RuntimeException("Chofer no encontrado"));

            if (!chofer.getEstado().getEstado().equals("DISPONIBLE")) {
                throw new RuntimeException("Chofer no disponible: " + chofer.getNombres());
            }



            // Cambiar estados a OCUPADO
            vehiculo.setEstado(estadoOcupado);
            vehiculoRepository.save(vehiculo);

            chofer.setEstado(estadoOcupado);
            choferRepository.save(chofer);

            // Obtener almacén
            Almacen almacen = almacenService.getAlmacenById(asignacion.getAlmacenId())
                    .orElseThrow(() -> new RuntimeException("Almacén no encontrado"));

            // Crear servicio_vehiculo
            ServicioVehiculo servicioVehiculo = new ServicioVehiculo();
            servicioVehiculo.setServicio(servicio);
            servicioVehiculo.setVehiculo(vehiculo);
            servicioVehiculo.setChofer(chofer);
            servicioVehiculo.setAlmacen(almacen);
            servicioVehiculo.setEstado(estadoAsignado);
            servicioVehiculo.setVolumenT(null);

            servicioVehiculoRepository.save(servicioVehiculo);

        } catch (Exception e) {
            throw new RuntimeException("Error al asignar vehículo: " + e.getMessage());
        }
    }

    @Override
    public List<ServicioDTO> getAllServicios() {
        try {
            List<Servicio> servicios = servicioRepository.findAll();
            return servicios.stream()
                    .map(servicioMapper::toDto)
                    .collect(java.util.stream.Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener servicios: " + e.getMessage());
        }
    }

    @Override
    public Optional<ServicioDTO> getServicioById(Long id) {
        try {
            return servicioRepository.findById(id)
                    .map(servicioMapper::toDto);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener servicio: " + e.getMessage());
        }
    }

    private ServicioDTO convertirServicioADTO(Servicio servicio) {
        try {
            ServicioDTO dto = new ServicioDTO();
            dto.setId(servicio.getId());
            dto.setCodigo(servicio.getCodigo());
            dto.setEmpresaId(servicio.getEmpresa().getId());
            dto.setEmpresaNombre(servicio.getEmpresa().getNombre());
            dto.setEstadoId(servicio.getEstado().getId());
            dto.setEstadoNombre(servicio.getEstado().getEstado());
            dto.setFecha(servicio.getFecha());

            // Obtener vehículos asignados
            List<ServicioVehiculo> serviciosVehiculo = servicioVehiculoRepository.findByServicioId(servicio.getId());
            List<ServicioVehiculoDTO> vehiculosAsignados = new ArrayList<>();

            for (ServicioVehiculo sv : serviciosVehiculo) {
                ServicioVehiculoDTO svDTO = new ServicioVehiculoDTO();
                svDTO.setId(sv.getId());
                svDTO.setServicioId(sv.getServicio().getId());
                svDTO.setVehiculoId(sv.getVehiculo().getId());
                svDTO.setVehiculoPlaca(sv.getVehiculo().getPlaca());
                svDTO.setChoferId(sv.getChofer().getId());
                svDTO.setChoferNombreCompleto(sv.getChofer().getNombres() + " " + sv.getChofer().getApellidos());
                svDTO.setAlmacenId(sv.getAlmacen().getId());
                svDTO.setAlmacenNombre(sv.getAlmacen().getNombre());
                svDTO.setVolumenT(sv.getVolumenT());
                svDTO.setEstadoId(sv.getEstado().getId());
                svDTO.setEstadoNombre(sv.getEstado().getEstado());

                vehiculosAsignados.add(svDTO);
            }

            dto.setVehiculosAsignados(vehiculosAsignados);
            return dto;

        } catch (Exception e) {
            throw new RuntimeException("Error al convertir servicio a DTO: " + e.getMessage());
        }
    }

    @Override
    public ServicioDTO actualizarServicio(Long servicioId, ActualizarServicioRequest request) {
        try {
            Servicio servicio = servicioRepository.findById(servicioId)
                    .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));

            // Validar que el servicio esté en estado REGISTRADO
            if (!servicio.getEstado().getEstado().equals("REGISTRADO")) {
                throw new RuntimeException("Solo se puede editar servicios en estado REGISTRADO");
            }

            // Validar empresa
            Empresa empresa = empresaRepository.findById(request.getEmpresaId())
                    .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

            // Actualizar datos básicos
            servicio.setEmpresa(empresa);
            servicio.setFecha(request.getFecha());

            // Eliminar vehículos asignados anteriores
            List<ServicioVehiculo> serviciosVehiculoExistentes = servicioVehiculoRepository.findByServicioId(servicioId);
            servicioVehiculoRepository.deleteAll(serviciosVehiculoExistentes);

            // Liberar estados de vehículos y choferes anteriores
            for (ServicioVehiculo sv : serviciosVehiculoExistentes) {
                Estado estadoDisponible = estadoRepository.findByEstado("DISPONIBLE")
                        .orElseThrow(() -> new RuntimeException("Estado DISPONIBLE no encontrado"));

                sv.getVehiculo().setEstado(estadoDisponible);
                sv.getChofer().setEstado(estadoDisponible);

                vehiculoRepository.save(sv.getVehiculo());
                choferRepository.save(sv.getChofer());
            }

            // Asignar nuevos vehículos
            Estado estadoOcupado = estadoRepository.findByEstado("OCUPADO")
                    .orElseThrow(() -> new RuntimeException("Estado OCUPADO no encontrado"));

            for (VehiculoAsignacionRequest vehiculoRequest : request.getVehiculosAsignados()) {
                Vehiculo vehiculo = vehiculoRepository.findById(vehiculoRequest.getVehiculoId())
                        .orElseThrow(() -> new RuntimeException("Vehículo no encontrado"));
                Chofer chofer = choferRepository.findById(vehiculoRequest.getChoferId())
                        .orElseThrow(() -> new RuntimeException("Chofer no encontrado"));
                Almacen almacen = almacenRepository.findById(vehiculoRequest.getAlmacenId())
                        .orElseThrow(() -> new RuntimeException("Almacén no encontrado"));

                // Validar disponibilidad
                if (!vehiculo.getEstado().getEstado().equals("DISPONIBLE")) {
                    throw new RuntimeException("El vehículo " + vehiculo.getPlaca() + " no está disponible");
                }
                if (!chofer.getEstado().getEstado().equals("DISPONIBLE")) {
                    throw new RuntimeException("El chofer " + chofer.getNombres() + " no está disponible");
                }

                // Cambiar estados a OCUPADO
                vehiculo.setEstado(estadoOcupado);
                chofer.setEstado(estadoOcupado);

                ServicioVehiculo servicioVehiculo = ServicioVehiculo.builder()
                        .servicio(servicio)
                        .vehiculo(vehiculo)
                        .chofer(chofer)
                        .almacen(almacen)
                        .estado(estadoRepository.findByEstado("ASIGNADO")
                                .orElseThrow(() -> new RuntimeException("Estado ASIGNADO no encontrado")))
                        .build();

                servicioVehiculoRepository.save(servicioVehiculo);
                vehiculoRepository.save(vehiculo);
                choferRepository.save(chofer);
            }

            Servicio servicioActualizado = servicioRepository.save(servicio);
            return convertirServicioADTO(servicioActualizado);

        } catch (Exception e) {
            throw new RuntimeException("Error al actualizar servicio: " + e.getMessage());
        }
    }

    @Override
    public void eliminarServicio(Long servicioId) {
        try {
            Servicio servicio = servicioRepository.findById(servicioId)
                    .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));

            // Validar que el servicio esté en estado REGISTRADO
            if (!servicio.getEstado().getEstado().equals("REGISTRADO")) {
                throw new RuntimeException("Solo se puede eliminar servicios en estado REGISTRADO");
            }

            // Liberar vehículos y choferes
            List<ServicioVehiculo> serviciosVehiculo = servicioVehiculoRepository.findByServicioId(servicioId);
            Estado estadoDisponible = estadoRepository.findByEstado("DISPONIBLE")
                    .orElseThrow(() -> new RuntimeException("Estado DISPONIBLE no encontrado"));

            for (ServicioVehiculo sv : serviciosVehiculo) {
                sv.getVehiculo().setEstado(estadoDisponible);
                sv.getChofer().setEstado(estadoDisponible);

                vehiculoRepository.save(sv.getVehiculo());
                choferRepository.save(sv.getChofer());
            }

            // Eliminar servicio vehículos
            servicioVehiculoRepository.deleteAll(serviciosVehiculo);

            // Eliminar servicio
            servicioRepository.delete(servicio);

        } catch (Exception e) {
            throw new RuntimeException("Error al eliminar servicio: " + e.getMessage());
        }
    }

    @Override
    public ServicioDTO getServicioByCodigo(String codigo) {
        try {
            Servicio servicio = servicioRepository.findByCodigo(codigo)
                    .orElseThrow(() -> new RuntimeException("Servicio no encontrado con código: " + codigo));
            return convertirServicioADTO(servicio);
        } catch (Exception e) {
            throw new RuntimeException("Error al buscar servicio por código: " + e.getMessage());
        }
    }

    @Override
    public List<ServicioDTO> buscarServiciosByCodigo(String codigo) {
        try {
            List<Servicio> servicios = servicioRepository.findByCodigoContainingIgnoreCase(codigo);
            List<ServicioDTO> resultado = new ArrayList<>();
            for (Servicio servicio : servicios) {
                resultado.add(convertirServicioADTO(servicio));
            }
            return resultado;
        } catch (Exception e) {
            throw new RuntimeException("Error al buscar servicios por código: " + e.getMessage());
        }
    }

    @Override
    public List<ServicioDTO> buscarServiciosByPlacaVehiculo(String placa) {
        try {
            List<ServicioVehiculo> serviciosVehiculo = servicioVehiculoRepository.findByVehiculoPlacaContainingIgnoreCase(placa);
            Set<Servicio> serviciosUnicos = new HashSet<>();
            for (ServicioVehiculo sv : serviciosVehiculo) {
                serviciosUnicos.add(sv.getServicio());
            }

            List<ServicioDTO> resultado = new ArrayList<>();
            for (Servicio servicio : serviciosUnicos) {
                resultado.add(convertirServicioADTO(servicio));
            }
            return resultado;
        } catch (Exception e) {
            throw new RuntimeException("Error al buscar servicios por placa: " + e.getMessage());
        }
    }
}
