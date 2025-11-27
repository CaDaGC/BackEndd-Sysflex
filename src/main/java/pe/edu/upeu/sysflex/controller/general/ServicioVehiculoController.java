package pe.edu.upeu.sysflex.controller.general;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.sysflex.dto.RegistroAlmacenRequest;
import pe.edu.upeu.sysflex.dto.RegistroAlmacenResponseDTO;
import pe.edu.upeu.sysflex.service.general.service.ServicioVehiculoService;

import java.util.Map;

@RestController
@RequestMapping("/api/servicio-vehiculo")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ServicioVehiculoController {

    private final ServicioVehiculoService servicioVehiculoService;

    @PostMapping("/entrada-almacen")
    public ResponseEntity<?> registrarEntradaAlmacen(@Valid @RequestBody RegistroAlmacenRequest request) {
        try {
            RegistroAlmacenResponseDTO response = servicioVehiculoService.registrarEntradaAlmacen(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/salida-almacen")
    public ResponseEntity<?> registrarSalidaAlmacen(@Valid @RequestBody RegistroAlmacenRequest request) {
        try {
            RegistroAlmacenResponseDTO response = servicioVehiculoService.registrarSalidaAlmacen(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

}
