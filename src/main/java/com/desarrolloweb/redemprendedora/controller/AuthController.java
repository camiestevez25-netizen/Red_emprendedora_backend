package com.desarrolloweb.redemprendedora.controller;

import com.desarrolloweb.redemprendedora.dto.LoginRequestDTO;
import com.desarrolloweb.redemprendedora.dto.LoginResponseDTO;
import com.desarrolloweb.redemprendedora.dto.OlvideContrasenaRequestDTO;
import com.desarrolloweb.redemprendedora.dto.RestablecerContrasenaRequestDTO;
import com.desarrolloweb.redemprendedora.service.RecuperacionContrasenaService;
import java.util.Map;
import com.desarrolloweb.redemprendedora.entity.Usuario;
import com.desarrolloweb.redemprendedora.exception.ResourceNotFoundException;
import com.desarrolloweb.redemprendedora.repository.UsuarioRepository;
import com.desarrolloweb.redemprendedora.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final RecuperacionContrasenaService recuperacionService;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          UsuarioRepository usuarioRepository,
                          RecuperacionContrasenaService recuperacionService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.recuperacionService = recuperacionService;
    }

    // POST /api/auth/olvide-contrasena  { "email": "..." }
    // Responde siempre lo mismo, exista o no el mail, para no revelar quien esta registrada
    @PostMapping("/olvide-contrasena")
    public ResponseEntity<Map<String, String>> olvideContrasena(@Valid @RequestBody OlvideContrasenaRequestDTO dto) {
        recuperacionService.solicitar(dto.getEmail());
        return ResponseEntity.ok(Map.of("mensaje",
                "Si el mail está registrado, te enviamos un link para cambiar la contraseña."));
    }

    // POST /api/auth/restablecer-contrasena  { "token": "...", "contrasenaNueva": "..." }
    @PostMapping("/restablecer-contrasena")
    public ResponseEntity<Map<String, String>> restablecerContrasena(
            @Valid @RequestBody RestablecerContrasenaRequestDTO dto) {
        recuperacionService.restablecer(dto.getToken(), dto.getContrasenaNueva());
        return ResponseEntity.ok(Map.of("mensaje", "Listo, ya podés iniciar sesión con tu contraseña nueva."));
    }

    // POST /api/auth/login  { "email": "...", "contrasena": "..." }
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        String email = dto.getEmail().trim().toLowerCase();

        // Valida email y contraseña con BCrypt. Si están mal tira BadCredentialsException (401)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, dto.getContrasena()));

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con email: " + email));

        LoginResponseDTO respuesta = new LoginResponseDTO();
        respuesta.setToken(jwtService.generarToken(usuario.getEmail()));
        respuesta.setExpiraEnMs(jwtService.getExpiracionMs());
        respuesta.setIdUsuario(usuario.getIdUsuario());
        respuesta.setNombre(usuario.getNombre());
        respuesta.setEmail(usuario.getEmail());
        respuesta.setRoles(usuario.getRoles().stream()
                .map(rol -> rol.getNombre().name())
                .sorted()
                .toList());
        return ResponseEntity.ok(respuesta);
    }
}
