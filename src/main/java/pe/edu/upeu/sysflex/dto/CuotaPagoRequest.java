package pe.edu.upeu.sysflex.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuotaPagoRequest {
    @NotNull(message = "El número de cuota es obligatorio")
    @Min(value = 1, message = "El número de cuota debe ser al menos 1")
    private Integer numeroCuota;

    @NotNull(message = "La fecha de pago es obligatoria")
    @FutureOrPresent(message = "La fecha de pago debe ser hoy o en el futuro")
    private LocalDate fechaPago;

    @NotNull(message = "El estado es obligatorio")
    private Long estadoId;
}
