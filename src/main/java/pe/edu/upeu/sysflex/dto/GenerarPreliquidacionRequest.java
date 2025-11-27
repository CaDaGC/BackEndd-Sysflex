package pe.edu.upeu.sysflex.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GenerarPreliquidacionRequest {
    @NotNull(message = "El servicio vehículo es obligatorio")
    private Long servicioVehiculoId;

    @NotNull(message = "La ruta es obligatoria")
    private Long rutaId;

    @DecimalMin(value = "0.0", message = "El gasto adicional no puede ser negativo")
    private BigDecimal gastoAdicional;

    private String motivoGa;
}
