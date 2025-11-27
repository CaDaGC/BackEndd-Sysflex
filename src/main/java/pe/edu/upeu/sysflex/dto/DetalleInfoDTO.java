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
public class DetalleInfoDTO {
    private Long id;
    private Long tiendaId;
    private String tiendaRazonSocial;
    private BigDecimal volumen;
    private Long estadoId;
    private String estadoNombre;
}
