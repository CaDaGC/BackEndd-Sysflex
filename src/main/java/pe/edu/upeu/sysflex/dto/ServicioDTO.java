package pe.edu.upeu.sysflex.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServicioDTO {
    private Long id;
    private String codigo;
    private Long empresaId;
    private String empresaNombre;
    private Long estadoId;
    private String estadoNombre;
    private LocalDate fecha;
    private List<ServicioVehiculoDTO> vehiculosAsignados;
}
