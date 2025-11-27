package pe.edu.upeu.sysflex.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetallePagoDTO {
    private Long id;
    private Integer numeroCuota;
    private BigDecimal montoCuota;
    private LocalDate fechaPago;
    private Long estadoId;
    private String estadoNombre;
}
