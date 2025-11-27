package pe.edu.upeu.sysflex.mapper;

import org.mapstruct.Mapper;
import pe.edu.upeu.sysflex.dto.ServicioDTO;
import pe.edu.upeu.sysflex.dto.ServicioVehiculoDTO;
import pe.edu.upeu.sysflex.entity.Servicio;
import pe.edu.upeu.sysflex.entity.ServicioVehiculo;

@Mapper(componentModel = "spring")
public interface ServicioMapper {
    default ServicioDTO toDto(Servicio servicio) {
        if (servicio == null) return null;

        ServicioDTO dto = new ServicioDTO();
        dto.setId(servicio.getId());
        dto.setCodigo(servicio.getCodigo());

        // Cargar empresa
        if (servicio.getEmpresa() != null) {
            dto.setEmpresaId(servicio.getEmpresa().getId());
            dto.setEmpresaNombre(servicio.getEmpresa().getNombre());
        }

        // Cargar estado
        if (servicio.getEstado() != null) {
            dto.setEstadoId(servicio.getEstado().getId());
            dto.setEstadoNombre(servicio.getEstado().getEstado());
        }

        dto.setFecha(servicio.getFecha());

        // Cargar vehículos asignados
        if (servicio.getServicioVehiculos() != null && !servicio.getServicioVehiculos().isEmpty()) {
            dto.setVehiculosAsignados(
                    servicio.getServicioVehiculos().stream()
                            .map(this::toServicioVehiculoDto)
                            .collect(java.util.stream.Collectors.toList())
            );
        } else {
            dto.setVehiculosAsignados(new java.util.ArrayList<>());
        }

        return dto;
    }

    default ServicioVehiculoDTO toServicioVehiculoDto(ServicioVehiculo sv) {
        if (sv == null) return null;

        ServicioVehiculoDTO dto = new ServicioVehiculoDTO();
        dto.setId(sv.getId());

        if (sv.getServicio() != null) {
            dto.setServicioId(sv.getServicio().getId());
        }

        if (sv.getVehiculo() != null) {
            dto.setVehiculoId(sv.getVehiculo().getId());
            dto.setVehiculoPlaca(sv.getVehiculo().getPlaca());
        }

        if (sv.getChofer() != null) {
            dto.setChoferId(sv.getChofer().getId());
            dto.setChoferNombreCompleto(sv.getChofer().getNombres() + " " + sv.getChofer().getApellidos());
        }

        if (sv.getAlmacen() != null) {
            dto.setAlmacenId(sv.getAlmacen().getId());
            dto.setAlmacenNombre(sv.getAlmacen().getNombre());
        }

        dto.setVolumenT(sv.getVolumenT());

        if (sv.getEstado() != null) {
            dto.setEstadoId(sv.getEstado().getId());
            dto.setEstadoNombre(sv.getEstado().getEstado());
        }

        return dto;
    }
}
