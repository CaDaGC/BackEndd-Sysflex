package pe.edu.upeu.sysflex.controller.general;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upeu.sysflex.entity.Empresa;
import pe.edu.upeu.sysflex.repository.EmpresaRepository;

import java.util.List;

@RestController
@RequestMapping("/api/v1/empresas")
@CrossOrigin(origins = "*")
public class EmpresaController {
    private final EmpresaRepository empresaRepository;

    public EmpresaController(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    @GetMapping
    public ResponseEntity<List<Empresa>> getAllEmpresas() {
        try {
            List<Empresa> empresas = empresaRepository.findAll();
            return ResponseEntity.ok(empresas);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
