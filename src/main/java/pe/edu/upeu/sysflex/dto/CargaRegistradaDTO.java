package pe.edu.upeu.sysflex.dto;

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
public class CargaRegistradaDTO {
    private Long servicioVehiculoId;
    private String vehiculoPlaca;
    private BigDecimal capacidadVehiculo; // m³
    private BigDecimal volumenTotal; // m³
    private String estadoAnterior;
    private String estadoNuevo;
    private List<DetalleRegistradoDTO> detalles;
}
