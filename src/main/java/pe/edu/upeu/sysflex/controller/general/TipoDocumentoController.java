package pe.edu.upeu.sysflex.controller.general;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upeu.sysflex.entity.TipoDocumento;
import pe.edu.upeu.sysflex.repository.TipoDocumentoRepository;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tipo-documento")
@CrossOrigin(origins = "*")
public class TipoDocumentoController {
    private final TipoDocumentoRepository tipoDocumentoRepository;

    public TipoDocumentoController(TipoDocumentoRepository tipoDocumentoRepository) {
        this.tipoDocumentoRepository = tipoDocumentoRepository;
    }


    @GetMapping
    public ResponseEntity<List<TipoDocumento>> getAllTiendas() {
        try {
            List<TipoDocumento> tiposdocs = tipoDocumentoRepository.findAll();
            return ResponseEntity.ok(tiposdocs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
