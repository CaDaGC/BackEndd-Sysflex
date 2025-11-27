package pe.edu.upeu.sysflex.controller.general;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upeu.sysflex.entity.Tienda;
import pe.edu.upeu.sysflex.repository.TiendaRepository;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tiendas")
@CrossOrigin(origins = "*")
public class TiendaController {
    private final TiendaRepository tiendaRepository;

    public TiendaController(TiendaRepository tiendaRepository) {
        this.tiendaRepository = tiendaRepository;
    }

    @GetMapping
    public ResponseEntity<List<Tienda>> getAllTiendas() {
        try {
            List<Tienda> tiendas = tiendaRepository.findAll();
            return ResponseEntity.ok(tiendas);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
