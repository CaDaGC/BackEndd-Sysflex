package pe.edu.upeu.sysflex.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagoDTO {
    private Long id;
    private Long servicioId;
    private String servicioCodigo;
    private LocalDate servicioFecha;
    private Long tipoPagoId;
    private String tipoPagoNombre;
    private BigDecimal montoTotal;
    private Integer cantidadCuotas;
    private Long estadoId;
    private String estadoNombre;
    private List<DetallePagoDTO> detallePagos;
}
