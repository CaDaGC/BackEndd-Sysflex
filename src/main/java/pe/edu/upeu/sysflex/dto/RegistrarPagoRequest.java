package pe.edu.upeu.sysflex.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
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
public class RegistrarPagoRequest {
    @NotNull(message = "El servicio es obligatorio")
    private Long servicioId;

    @NotNull(message = "El tipo de pago es obligatorio")
    private Long tipoPagoId;

    @Min(value = 1, message = "La cantidad de cuotas debe ser al menos 1")
    private Integer cantidadCuotas;

    @Valid
    @NotEmpty(message = "Debe registrar al menos una cuota")
    private List<CuotaPagoRequest> cuotas;
}
