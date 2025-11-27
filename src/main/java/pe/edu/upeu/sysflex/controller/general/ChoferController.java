package pe.edu.upeu.sysflex.controller.general;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upeu.sysflex.entity.Chofer;
import pe.edu.upeu.sysflex.service.general.service.ChoferService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/choferes")
@CrossOrigin(origins = "*")
public class ChoferController {
    private final ChoferService choferService;

    public ChoferController(ChoferService choferService) {
        this.choferService = choferService;
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<Chofer>> getChoferesDisponibles() {
        try {
            List<Chofer> choferes = choferService.getChoferesDisponibles();
            return ResponseEntity.ok(choferes);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
