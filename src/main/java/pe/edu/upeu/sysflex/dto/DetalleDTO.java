package pe.edu.upeu.sysflex.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleDTO {
    private Long id;
    private Long tiendaId;
    private String tiendaRazonSocial;
    private Double volumen;
    private Long servicioVehiculoId;
    private Long estadoId;
    private String estadoNombre;
}
