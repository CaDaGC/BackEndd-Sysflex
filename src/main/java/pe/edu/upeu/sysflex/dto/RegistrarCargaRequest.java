package pe.edu.upeu.sysflex.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistrarCargaRequest {
    @NotNull(message = "El servicio vehículo es obligatorio")
    private Long servicioVehiculoId;

    @NotEmpty(message = "Debe registrar al menos un detalle")
    private List<DetalleCargaRequest> detalles;
}
