package pe.edu.upeu.sysflex.controller.general;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.sysflex.dto.FinalizarEntregasRequest;
import pe.edu.upeu.sysflex.dto.ServicioVehiculoFinalizadoDTO;
import pe.edu.upeu.sysflex.dto.VerificacionDetallesResponse;
import pe.edu.upeu.sysflex.service.general.service.FinalizarEntregasService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/finalizar-entregas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FinalizarEntregasController {
    private final FinalizarEntregasService finalizarEntregasService;

    @PostMapping
    public ResponseEntity<?> finalizarEntregas(@Valid @RequestBody FinalizarEntregasRequest request) {
        try {
            ServicioVehiculoFinalizadoDTO resultado = finalizarEntregasService.finalizarEntregas(request);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/listos-para-finalizar")
    public ResponseEntity<List<ServicioVehiculoFinalizadoDTO>> getServiciosListosParaFinalizar() {
        try {
            List<ServicioVehiculoFinalizadoDTO> serviciosListos =
                    finalizarEntregasService.getServiciosVehiculoListosParaFinalizar();
            return ResponseEntity.ok(serviciosListos);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{servicioVehiculoId}/verificar-detalles")
    public ResponseEntity<VerificacionDetallesResponse> verificarDetallesEntregados(
            @PathVariable Long servicioVehiculoId) {
        try {
            VerificacionDetallesResponse verificacion =
                    finalizarEntregasService.verificarEstadoDetalles(servicioVehiculoId);
            return ResponseEntity.ok(verificacion);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{servicioVehiculoId}/puede-finalizar")
    public ResponseEntity<Map<String, Object>> puedeFinalizarEntregas(@PathVariable Long servicioVehiculoId) {
        try {
            boolean puedeFinalizar = finalizarEntregasService.verificarDetallesEntregados(servicioVehiculoId);
            return ResponseEntity.ok(Map.of(
                    "servicioVehiculoId", servicioVehiculoId,
                    "puedeFinalizar", puedeFinalizar
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
