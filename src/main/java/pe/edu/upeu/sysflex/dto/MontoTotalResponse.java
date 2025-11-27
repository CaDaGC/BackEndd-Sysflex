package pe.edu.upeu.sysflex.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MontoTotalResponse {
    private Long servicioId;
    private BigDecimal montoTotal;
    private int totalVehiculos;
    private int vehiculosConPreliquidacion;
    private boolean todosConPreliquidacion;
    private String mensaje;
}
