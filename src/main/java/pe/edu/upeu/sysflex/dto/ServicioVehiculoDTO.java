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
public class ServicioVehiculoDTO {
    private Long id;
    private Long servicioId;
    private Long vehiculoId;
    private String vehiculoPlaca;
    private Long choferId;
    private String choferNombreCompleto;
    private Long almacenId;
    private String almacenNombre;
    private BigDecimal volumenT;
    private Long estadoId;
    private String estadoNombre;
}
