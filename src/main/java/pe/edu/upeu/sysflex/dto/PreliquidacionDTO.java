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
public class PreliquidacionDTO {
    private Long id;
    private Long servicioVehiculoId;
    private String vehiculoPlaca;
    private Long rutaId;
    private String rutaTipo;
    private BigDecimal costoRuta;
    private BigDecimal volumenT;
    private BigDecimal costoBase;
    private BigDecimal gastoAdicional;
    private String motivoGa;
    private BigDecimal costo;
}
