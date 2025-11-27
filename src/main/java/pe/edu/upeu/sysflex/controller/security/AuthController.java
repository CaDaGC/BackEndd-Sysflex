package pe.edu.upeu.sysflex.controller.security;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.sysflex.dto.security.JwtResponse;
import pe.edu.upeu.sysflex.dto.security.LoginRequest;
import pe.edu.upeu.sysflex.entity.security.Usuario;
import pe.edu.upeu.sysflex.repository.security.UsuarioRepository;
import pe.edu.upeu.sysflex.service.security.JwtService;
import pe.edu.upeu.sysflex.service.security.PermissionService;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PermissionService permissionService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        Usuario usuario = usuarioRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        List<String> operations = permissionService.getOperationNamesByUser(usuario);
        String token = jwtService.generateToken(
                userDetails,
                usuario,
                operations
        );

        return ResponseEntity.ok(new JwtResponse(token));
    }
}