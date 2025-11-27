// UsuarioMapper.java
package pe.edu.upeu.sysflex.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.edu.upeu.sysflex.dto.UsuarioDTO;
import pe.edu.upeu.sysflex.entity.security.Usuario;
import pe.edu.upeu.sysflex.mapper.base.BaseMapper;

@Mapper(componentModel = "spring")
public interface UsuarioMapper extends BaseMapper<Usuario, UsuarioDTO> {

    @Override
    @Mapping(target = "rol", expression = "java(entity.getRol().getNombre())")
    UsuarioDTO toDTO(Usuario entity);

    @Override
    @Mapping(target = "rol", ignore = true)
    Usuario toEntity(UsuarioDTO dto);
}