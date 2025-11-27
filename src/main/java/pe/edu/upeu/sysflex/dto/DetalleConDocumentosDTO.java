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
public class DetalleConDocumentosDTO {
    private Long id;
    private Long tiendaId;
    private String tiendaNombre;
    private String tiendaRuc;
    private String tiendaTelefono;
    private String tiendaDireccion;
    private BigDecimal volumen; // m³
    private Long estadoId;
    private String estadoNombre;
    private List<DocumentoDetalleDTO> documentos;
}
