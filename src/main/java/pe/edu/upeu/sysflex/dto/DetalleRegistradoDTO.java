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
public class DetalleRegistradoDTO {
    private Long id;
    private Long tiendaId;
    private String tiendaNombre;
    private BigDecimal volumen; // m³
    private List<DocumentoRegistradoDTO> documentos;
}
