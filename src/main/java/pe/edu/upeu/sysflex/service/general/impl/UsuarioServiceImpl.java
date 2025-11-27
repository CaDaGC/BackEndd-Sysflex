// UsuarioServiceImpl.java
package pe.edu.upeu.sysflex.service.general.impl;

import lombok.RequiredArgsConstructor;
import org.hibernate.service.spi.ServiceException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.sysflex.dto.UsuarioDTO;
import pe.edu.upeu.sysflex.entity.security.Rol;
import pe.edu.upeu.sysflex.entity.security.Usuario;
import pe.edu.upeu.sysflex.mapper.UsuarioMapper;
import pe.edu.upeu.sysflex.repository.security.RolRepository;
import pe.edu.upeu.sysflex.repository.security.UsuarioRepository;
import pe.edu.upeu.sysflex.service.general.service.UsuarioService;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class UsuarioServiceImpl implements UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<UsuarioDTO> findAll() throws ServiceException {
        try {
            List<Usuario> usuarios = usuarioRepository.findAll();
            return usuarioMapper.toDTOList(usuarios);
        } catch (Exception e) {
            throw new ServiceException("Error al obtener usuarios", e);
        }
    }

    @Override
    public Optional<UsuarioDTO> findById(long id) throws ServiceException {
        try {
            return usuarioRepository.findById(id).map(usuarioMapper::toDTO);
        } catch (Exception e) {
            throw new ServiceException("Error al buscar usuario por id", e);
        }
    }

    @Override
    public List<UsuarioDTO> findByObject(UsuarioDTO usuarioDTO) throws ServiceException {
        return List.of();
    }

    @Override
    @Transactional
    public UsuarioDTO save(UsuarioDTO usuarioDTO) throws ServiceException {
        try {
            Usuario usuario = usuarioMapper.toEntity(usuarioDTO);
            usuario.setPassword(passwordEncoder.encode(usuarioDTO.getPassword()));

            Rol rol = rolRepository.findByNombre(usuarioDTO.getRol())
                    .orElseThrow(() -> new ServiceException("Rol no encontrado"));
            usuario.setRol(rol);

            Usuario saved = usuarioRepository.save(usuario);
            return usuarioMapper.toDTO(saved);
        } catch (Exception e) {
            throw new ServiceException("Error al guardar usuario", e);
        }
    }

    @Override
    @Transactional
    public UsuarioDTO update(UsuarioDTO usuarioDTO) throws ServiceException {
        try {
            Optional<Usuario> existing = usuarioRepository.findById(usuarioDTO.getId());
            if (existing.isPresent()) {
                Usuario usuario = existing.get();
                usuario.setUsername(usuarioDTO.getUsername());

                if (usuarioDTO.getPassword() != null && !usuarioDTO.getPassword().isEmpty()) {
                    usuario.setPassword(passwordEncoder.encode(usuarioDTO.getPassword()));
                }

                Rol rol = rolRepository.findByNombre(usuarioDTO.getRol())
                        .orElseThrow(() -> new ServiceException("Rol no encontrado"));
                usuario.setRol(rol);

                Usuario updated = usuarioRepository.save(usuario);
                return usuarioMapper.toDTO(updated);
            }
            throw new ServiceException("Usuario no encontrado");
        } catch (Exception e) {
            throw new ServiceException("Error al actualizar usuario", e);
        }
    }

    @Override
    @Transactional
    public void deleteLogic(Long id) throws ServiceException {
        try {
            Usuario usuario = usuarioRepository.findById(id)
                    .orElseThrow(() -> new ServiceException("Usuario no encontrado"));
            usuarioRepository.delete(usuario);
        } catch (Exception e) {
            throw new ServiceException("Error al eliminar usuario", e);
        }
    }
}