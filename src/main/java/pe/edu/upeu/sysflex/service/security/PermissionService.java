package pe.edu.upeu.sysflex.service.security;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.upeu.sysflex.entity.security.Usuario;
import pe.edu.upeu.sysflex.repository.security.GrantedPermissionRepository;

import java.util.List;

@Service
public class PermissionService {

    @Autowired
    private GrantedPermissionRepository grantedPermissionRepository;

    public List<String> getOperationNamesByUser(Usuario user) {
        return grantedPermissionRepository.findByRolId(user.getRol().getId())
                .stream()
                .map(gp -> gp.getOperacion().getNombre())
                .toList();
    }
}