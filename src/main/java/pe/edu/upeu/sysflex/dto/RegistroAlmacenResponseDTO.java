package pe.edu.upeu.sysflex.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroAlmacenResponseDTO {
    private Long servicioVehiculoId;
    private String vehiculoPlaca;
    private String tipoRegistro; // "ENTRADA" o "SALIDA"
    private LocalDateTime fechaHora;
    private String estadoAnterior;
    private String estadoNuevo;
    private String mensaje;
}
