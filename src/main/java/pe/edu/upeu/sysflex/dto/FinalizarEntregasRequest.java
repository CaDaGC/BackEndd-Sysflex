package pe.edu.upeu.sysflex.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinalizarEntregasRequest {
    @NotNull(message = "El servicio vehículo es obligatorio")
    private Long servicioVehiculoId;
}
