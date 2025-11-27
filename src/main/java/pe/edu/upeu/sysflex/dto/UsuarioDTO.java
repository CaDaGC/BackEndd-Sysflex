// UsuarioDTO.java
package pe.edu.upeu.sysflex.dto;

import lombok.Data;

@Data
public class UsuarioDTO {
    private Long id;
    private String username;
    private String password;
    private String rol;
}