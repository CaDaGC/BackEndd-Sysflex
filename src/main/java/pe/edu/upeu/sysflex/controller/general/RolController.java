// RolController.java
package pe.edu.upeu.sysflex.controller.general;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.sysflex.controller.error.BusinessException;
import pe.edu.upeu.sysflex.controller.error.ResourceNotFoundException;
import pe.edu.upeu.sysflex.dto.RolDTO;
import pe.edu.upeu.sysflex.service.general.service.RolService;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/roles")
@CrossOrigin(origins = "*")
public class RolController {
    private final RolService rolService;

    @GetMapping
    public ResponseEntity<List<RolDTO>> findAll() {
        List<RolDTO> roles = rolService.findAll();
        if (roles == null || roles.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(roles);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RolDTO> findById(@PathVariable Long id) {
        RolDTO rol = rolService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rol con id " + id + " no existe"));
        return ResponseEntity.ok(rol);
    }

    @PreAuthorize("hasAuthority('CREATE_ROL')")
    @PostMapping
    public ResponseEntity<RolDTO> create(@Valid @RequestBody RolDTO rolDTO) {
        if (rolDTO.getId() != null) {
            throw new BusinessException("No se permite crear con ID predefinido");
        }
        RolDTO created = rolService.save(rolDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PreAuthorize("hasAuthority('UPDATE_ROL')")
    @PutMapping("/{id}")
    public ResponseEntity<RolDTO> update(@PathVariable Long id, @Valid @RequestBody RolDTO rolDTO) {
        rolService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el rol con id " + id));
        rolDTO.setId(id);
        RolDTO updated = rolService.update(rolDTO);
        return ResponseEntity.ok(updated);
    }

    @PreAuthorize("hasAuthority('DELETE_ROL')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        rolService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe rol con id " + id));
        rolService.deleteLogic(id);
        return ResponseEntity.ok("Rol desactivado correctamente");
    }
}