// RolMapper.java
package pe.edu.upeu.sysflex.mapper;

import org.mapstruct.Mapper;
import pe.edu.upeu.sysflex.dto.RolDTO;
import pe.edu.upeu.sysflex.entity.security.Rol;
import pe.edu.upeu.sysflex.mapper.base.BaseMapper;

@Mapper(componentModel = "spring")
public interface RolMapper extends BaseMapper<Rol, RolDTO> {
}