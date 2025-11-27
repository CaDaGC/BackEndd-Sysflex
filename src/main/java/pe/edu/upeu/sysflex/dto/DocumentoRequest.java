package pe.edu.upeu.sysflex.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentoRequest {
    @NotNull(message = "El tipo de documento es obligatorio")
    private Long tipoDocumentoId;

    private String observacion;
}
