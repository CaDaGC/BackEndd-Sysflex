package pe.edu.upeu.sysflex.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentoRegistradoDTO {
    private Long id;
    private Long tipoDocumentoId;
    private String tipoDocumentoNombre;
    private String observacion;
    private String estado;
}
