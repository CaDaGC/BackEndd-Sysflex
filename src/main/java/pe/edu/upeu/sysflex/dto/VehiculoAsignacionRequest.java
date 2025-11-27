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
public class VehiculoAsignacionRequest {
    @NotNull(message = "El vehículo es obligatorio")
    private Long vehiculoId;

    @NotNull(message = "El chofer es obligatorio")
    private Long choferId;

    @NotNull(message = "El almacén es obligatorio")
    private Long almacenId;
}
