package pe.edu.upeu.sysflex.controller.general;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.sysflex.dto.*;
import pe.edu.upeu.sysflex.entity.TipoRuta;
import pe.edu.upeu.sysflex.repository.TipoRutaRepository;
import pe.edu.upeu.sysflex.service.general.service.PreliquidacionService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/preliquidaciones")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PreliquidacionController {
    private final PreliquidacionService preliquidacionService;
    private final TipoRutaRepository tipoRutaRepository;

    @PostMapping
    public ResponseEntity<?> generarPreliquidacion(@Valid @RequestBody GenerarPreliquidacionRequest request) {
        try {
            PreliquidacionDTO resultado = preliquidacionService.generarPreliquidacion(request);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarPreliquidacion(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarPreliquidacionRequest request) {
        try {
            PreliquidacionDTO resultado = preliquidacionService.actualizarPreliquidacion(id, request);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarPreliquidacion(@PathVariable Long id) {
        try {
            preliquidacionService.eliminarPreliquidacion(id);
            return ResponseEntity.ok(Map.of("message", "Preliquidación eliminada correctamente"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/calcular-monto-total")
    public ResponseEntity<?> calcularMontoTotalServicio(@Valid @RequestBody CalcularMontoTotalRequest request) {
        try {
            MontoTotalResponse resultado = preliquidacionService.calcularMontoTotalServicio(request);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/servicio-vehiculo/{servicioVehiculoId}")
    public ResponseEntity<List<PreliquidacionDTO>> getPreliquidacionesByServicioVehiculo(
            @PathVariable Long servicioVehiculoId) {
        try {
            List<PreliquidacionDTO> preliquidaciones =
                    preliquidacionService.getPreliquidacionesByServicioVehiculo(servicioVehiculoId);
            return ResponseEntity.ok(preliquidaciones);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/servicio/{servicioId}")
    public ResponseEntity<List<PreliquidacionDTO>> getPreliquidacionesByServicio(@PathVariable Long servicioId) {
        try {
            List<PreliquidacionDTO> preliquidaciones =
                    preliquidacionService.getPreliquidacionesByServicio(servicioId);
            return ResponseEntity.ok(preliquidaciones);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/listos-para-preliquidacion")
    public ResponseEntity<List<ServicioVehiculoDTO>> getServiciosListosParaPreliquidacion() {
        try {
            List<ServicioVehiculoDTO> serviciosListos =
                    preliquidacionService.getServiciosVehiculoListosParaPreliquidacion();
            return ResponseEntity.ok(serviciosListos);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/servicio/{servicioId}/verificar-estado")
    public ResponseEntity<MontoTotalResponse> verificarEstadoPreliquidaciones(@PathVariable Long servicioId) {
        try {
            MontoTotalResponse estado = preliquidacionService.verificarEstadoPreliquidaciones(servicioId);
            return ResponseEntity.ok(estado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/rutas")
    public ResponseEntity<List<TipoRuta>> getTodasLasRutas() {
        try {
            List<TipoRuta> rutas = tipoRutaRepository.findAll();
            return ResponseEntity.ok(rutas);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
