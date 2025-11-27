package pe.edu.upeu.sysflex.controller.general;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upeu.sysflex.entity.Almacen;
import pe.edu.upeu.sysflex.repository.AlmacenRepository;

import java.util.List;

@RestController
@RequestMapping("/api/v1/almacenes")
@CrossOrigin(origins = "*")
public class AlmacenController {
    private final AlmacenRepository almacenRepository;

    public AlmacenController(AlmacenRepository almacenRepository) {
        this.almacenRepository = almacenRepository;
    }

    @GetMapping
    public ResponseEntity<List<Almacen>> getAllAlmacenes() {
        try {
            List<Almacen> almacenes = almacenRepository.findAll();
            return ResponseEntity.ok(almacenes);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
