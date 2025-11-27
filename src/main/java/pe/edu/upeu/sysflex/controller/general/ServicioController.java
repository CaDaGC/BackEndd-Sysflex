package pe.edu.upeu.sysflex.controller.general;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.sysflex.dto.ActualizarServicioRequest;
import pe.edu.upeu.sysflex.dto.CrearServicioRequest;
import pe.edu.upeu.sysflex.dto.ServicioDTO;
import pe.edu.upeu.sysflex.service.general.service.ServicioService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/servicios")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ServicioController {

    private final ServicioService servicioService;

    @PostMapping
    public ResponseEntity<?> crearServicio(@Valid @RequestBody CrearServicioRequest request) {
        try {
            ServicioDTO servicioCreado = servicioService.crearServicio(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(servicioCreado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<ServicioDTO>> getAllServicios() {
        try {
            List<ServicioDTO> servicios = servicioService.getAllServicios();
            return ResponseEntity.ok(servicios);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServicioDTO> getServicioById(@PathVariable Long id) {
        try {
            return servicioService.getServicioById(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarServicio(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarServicioRequest request) {
        try {
            ServicioDTO servicioActualizado = servicioService.actualizarServicio(id, request);
            return ResponseEntity.ok(servicioActualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarServicio(@PathVariable Long id) {
        try {
            servicioService.eliminarServicio(id);
            return ResponseEntity.ok(Map.of("message", "Servicio eliminado correctamente"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }


    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<?> getServicioByCodigo(@PathVariable String codigo) {
        try {
            ServicioDTO servicio = servicioService.getServicioByCodigo(codigo);
            return ResponseEntity.ok(servicio);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }


    @GetMapping("/buscar/codigo/{codigo}")
    public ResponseEntity<List<ServicioDTO>> buscarServiciosByCodigo(@PathVariable String codigo) {
        try {
            List<ServicioDTO> servicios = servicioService.buscarServiciosByCodigo(codigo);
            return ResponseEntity.ok(servicios);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/buscar/placa/{placa}")
    public ResponseEntity<List<ServicioDTO>> buscarServiciosByPlaca(@PathVariable String placa) {
        try {
            List<ServicioDTO> servicios = servicioService.buscarServiciosByPlacaVehiculo(placa);
            return ResponseEntity.ok(servicios);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}