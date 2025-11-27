package pe.edu.upeu.sysflex.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerificacionDetallesResponse {
    private Long servicioVehiculoId;
    private int totalDetalles;
    private int detallesEntregados;
    private boolean todosEntregados;
    private List<DetalleInfoDTO> detalles;
}
