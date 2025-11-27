package pe.edu.upeu.sysflex.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleCargaRequest {
    @NotNull(message = "La tienda es obligatoria")
    private Long tiendaId;

    @NotNull(message = "El volumen es obligatorio")
    @DecimalMin(value = "0.01", message = "El volumen debe ser mayor a 0")
    private BigDecimal volumen; // En m³

    @NotEmpty(message = "Debe seleccionar al menos un tipo de documento")
    private List<DocumentoRequest> documentos;
}
