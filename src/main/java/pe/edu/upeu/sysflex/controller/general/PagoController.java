package pe.edu.upeu.sysflex.controller.general;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.sysflex.dto.ActualizarPagoRequest;
import pe.edu.upeu.sysflex.dto.PagoDTO;
import pe.edu.upeu.sysflex.dto.RegistrarPagoRequest;
import pe.edu.upeu.sysflex.entity.TipoPago;
import pe.edu.upeu.sysflex.repository.TipoPagoRepository;
import pe.edu.upeu.sysflex.service.general.service.PagoService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/pagos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PagoController {
    private final PagoService pagoService;
    private final TipoPagoRepository tipoPagoRepository;

    @PostMapping
    public ResponseEntity<?> registrarPago(@Valid @RequestBody RegistrarPagoRequest request) {
        try {
            PagoDTO resultado = pagoService.registrarPago(request);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarPago(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarPagoRequest request) {
        try {
            PagoDTO resultado = pagoService.actualizarPago(id, request);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/servicio/{servicioId}")
    public ResponseEntity<?> getPagoByServicioId(@PathVariable Long servicioId) {
        try {
            PagoDTO pago = pagoService.getPagoByServicioId(servicioId);
            return ResponseEntity.ok(pago);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPagoById(@PathVariable Long id) {
        try {
            PagoDTO pago = pagoService.getPagoById(id);
            return ResponseEntity.ok(pago);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<PagoDTO>> getAllPagos() {
        try {
            List<PagoDTO> pagos = pagoService.getAllPagos();
            return ResponseEntity.ok(pagos);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<PagoDTO>> getPagosByEstado(@PathVariable String estado) {
        try {
            List<PagoDTO> pagos = pagoService.getPagosByEstado(estado);
            return ResponseEntity.ok(pagos);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/servicio/{servicioId}/verificar-preliquidaciones")
    public ResponseEntity<?> verificarPreliquidacionesCompletas(@PathVariable Long servicioId) {
        try {
            boolean preliquidacionesCompletas = pagoService.verificarPreliquidacionesCompletas(servicioId);
            return ResponseEntity.ok(Map.of(
                    "servicioId", servicioId,
                    "preliquidacionesCompletas", preliquidacionesCompletas,
                    "mensaje", preliquidacionesCompletas ?
                            "Preliquidaciones completas - Puede registrar pago" :
                            "Faltan preliquidaciones - No puede registrar pago"
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/tipos-pago")
    public ResponseEntity<List<TipoPago>> getTiposPago() {
        try {
            List<TipoPago> tiposPago = tipoPagoRepository.findAllByOrderByTipo();
            return ResponseEntity.ok(tiposPago);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
