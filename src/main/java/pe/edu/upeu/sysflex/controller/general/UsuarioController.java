// UsuarioController.java
package pe.edu.upeu.sysflex.controller.general;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.sysflex.controller.error.BusinessException;
import pe.edu.upeu.sysflex.controller.error.ResourceNotFoundException;
import pe.edu.upeu.sysflex.dto.UsuarioDTO;
import pe.edu.upeu.sysflex.service.general.service.UsuarioService;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {
    private final UsuarioService usuarioService;

    @PreAuthorize("hasAuthority('READ_USUARIO')")
    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> findAll() {
        List<UsuarioDTO> usuarios = usuarioService.findAll();
        if (usuarios == null || usuarios.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDTO> findById(@PathVariable Long id) {
        UsuarioDTO usuario = usuarioService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario con id " + id + " no existe"));
        return ResponseEntity.ok(usuario);
    }

    @PreAuthorize("hasAuthority('CREATE_USUARIO')")
    @PostMapping
    public ResponseEntity<UsuarioDTO> create(@Valid @RequestBody UsuarioDTO usuarioDTO) {
        if (usuarioDTO.getId() != null) {
            throw new BusinessException("No se permite crear con ID predefinido");
        }
        UsuarioDTO created = usuarioService.save(usuarioDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PreAuthorize("hasAuthority('UPDATE_USUARIO')")
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDTO> update(@PathVariable Long id, @Valid @RequestBody UsuarioDTO usuarioDTO) {
        usuarioService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario con id " + id));
        usuarioDTO.setId(id);
        UsuarioDTO updated = usuarioService.update(usuarioDTO);
        return ResponseEntity.ok(updated);
    }

    @PreAuthorize("hasAuthority('DELETE_USUARIO')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        usuarioService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe usuario con id " + id));
        usuarioService.deleteLogic(id);
        return ResponseEntity.ok("Usuario desactivado correctamente");
    }
}