package pe.edu.upeu.sysflex.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentoDetalleDTO {
    private Long id;
    private Long tipoDocumentoId;
    private String tipoDocumentoNombre;
    private String observacion;
    private String url1;
    private String url2;
    private LocalDate fecha1;
    private LocalDate fecha2;
    private Long estadoId;
    private String estadoNombre;
}
