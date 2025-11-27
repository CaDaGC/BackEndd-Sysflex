package pe.edu.upeu.sysflex.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActualizarServicioRequest {
    @NotNull(message = "La empresa es obligatoria")
    private Long empresaId;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    @NotEmpty(message = "Debe asignar al menos un vehículo")
    private List<VehiculoAsignacionRequest> vehiculosAsignados;
}
