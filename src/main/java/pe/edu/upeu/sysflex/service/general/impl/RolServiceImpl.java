// RolServiceImpl.java
package pe.edu.upeu.sysflex.service.general.impl;

import lombok.RequiredArgsConstructor;
import org.hibernate.service.spi.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.sysflex.dto.RolDTO;
import pe.edu.upeu.sysflex.entity.security.Rol;
import pe.edu.upeu.sysflex.mapper.RolMapper;
import pe.edu.upeu.sysflex.repository.security.RolRepository;
import pe.edu.upeu.sysflex.service.general.service.RolService;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class RolServiceImpl implements RolService {
    private final RolRepository rolRepository;
    private final RolMapper rolMapper;

    @Override
    public List<RolDTO> findAll() throws ServiceException {
        try {
            List<Rol> roles = rolRepository.findAll();
            return rolMapper.toDTOList(roles);
        } catch (Exception e) {
            throw new ServiceException("Error al obtener roles", e);
        }
    }

    @Override
    public Optional<RolDTO> findById(long id) throws ServiceException {
        try {
            return rolRepository.findById(id).map(rolMapper::toDTO);
        } catch (Exception e) {
            throw new ServiceException("Error al buscar rol por id", e);
        }
    }

    @Override
    public List<RolDTO> findByObject(RolDTO rolDTO) throws ServiceException {
        return List.of();
    }

    @Override
    @Transactional
    public RolDTO save(RolDTO rolDTO) throws ServiceException {
        try {
            Rol rol = rolMapper.toEntity(rolDTO);
            Rol saved = rolRepository.save(rol);
            return rolMapper.toDTO(saved);
        } catch (Exception e) {
            throw new ServiceException("Error al guardar rol", e);
        }
    }

    @Override
    @Transactional
    public RolDTO update(RolDTO rolDTO) throws ServiceException {
        try {
            Optional<Rol> existing = rolRepository.findById(rolDTO.getId());
            if (existing.isPresent()) {
                Rol rol = existing.get();
                rol.setNombre(rolDTO.getNombre());
                Rol updated = rolRepository.save(rol);
                return rolMapper.toDTO(updated);
            }
            throw new ServiceException("Rol no encontrado");
        } catch (Exception e) {
            throw new ServiceException("Error al actualizar rol", e);
        }
    }

    @Override
    @Transactional
    public void deleteLogic(Long id) throws ServiceException {
        try {
            Rol rol = rolRepository.findById(id)
                    .orElseThrow(() -> new ServiceException("Rol no encontrado"));
            rolRepository.delete(rol);
        } catch (Exception e) {
            throw new ServiceException("Error al eliminar rol", e);
        }
    }
}