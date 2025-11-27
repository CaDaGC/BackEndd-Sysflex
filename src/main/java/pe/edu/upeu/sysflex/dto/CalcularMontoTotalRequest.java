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
public class CalcularMontoTotalRequest {
    @NotNull(message = "El servicio es obligatorio")
    private Long servicioId;
}
