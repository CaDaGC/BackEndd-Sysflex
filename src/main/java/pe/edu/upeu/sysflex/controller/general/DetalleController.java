package pe.edu.upeu.sysflex.controller.general;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.sysflex.dto.*;
import pe.edu.upeu.sysflex.service.general.service.CargaService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/detalles")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DetalleController {
    private final CargaService cargaService;

    @PostMapping
    @PreAuthorize("hasAuthority('REGISTRAR_CARGA') or hasAuthority('ADMIN')")
    public ResponseEntity<?> registrarCarga(@Valid @RequestBody RegistrarCargaRequest request) {
        try {
            CargaRegistradaDTO response = cargaService.registrarCarga(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/servicio-vehiculo/{servicioVehiculoId}")
    @PreAuthorize("hasAuthority('LISTAR_DETALLES_POR_SERVICIO_VEHICULO') or hasAuthority('ADMIN')")
    public ResponseEntity<?> listarDetallesPorServicioVehiculo(@PathVariable Long servicioVehiculoId) {
        try {
            List<DetalleConDocumentosDTO> detalles = cargaService.listarDetallesPorServicioVehiculo(servicioVehiculoId);
            return ResponseEntity.ok(detalles);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{servicioVehiculoId}")
    @PreAuthorize("hasAuthority('ACTUALIZAR_CARGA') or hasAuthority('ADMIN')")
    public ResponseEntity<?> actualizarCarga(
            @PathVariable Long servicioVehiculoId,
            @Valid @RequestBody ActualizarCargaRequest request) {
        try {
            ServicioVehiculoDTO resultado = cargaService.actualizarCarga(servicioVehiculoId, request);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{servicioVehiculoId}")
    @PreAuthorize("hasAuthority('ELIMINAR_CARGA') or hasAuthority('ADMIN')")
    public ResponseEntity<?> eliminarCarga(@PathVariable Long servicioVehiculoId) {
        try {
            cargaService.eliminarCarga(servicioVehiculoId);
            return ResponseEntity.ok(Map.of("message", "Carga eliminada correctamente"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{servicioVehiculoId}")
    @PreAuthorize("hasAuthority('GET_CARGA_BY_SERVICIO_VEHICULO_ID') or hasAuthority('ADMIN')")
    public ResponseEntity<?> getCargaByServicioVehiculoId(@PathVariable Long servicioVehiculoId) {
        try {
            ServicioVehiculoDTO carga = cargaService.getCargaByServicioVehiculoId(servicioVehiculoId);
            return ResponseEntity.ok(carga);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/listos-para-carga")
    public ResponseEntity<List<ServicioVehiculoDTO>> getServiciosListosParaCarga() {
        try {
            // Este metodo necesitarías implementarlo en CargaService
            // List<ServicioVehiculoDTO> serviciosListos = cargaService.getServiciosListosParaCarga();
            // return ResponseEntity.ok(serviciosListos);
            return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
