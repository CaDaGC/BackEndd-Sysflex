package pe.edu.upeu.sysflex.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActualizarCargaRequest {
    @NotEmpty(message = "Debe registrar al menos un detalle")
    private List<DetalleCargaRequest> detalles;
}
