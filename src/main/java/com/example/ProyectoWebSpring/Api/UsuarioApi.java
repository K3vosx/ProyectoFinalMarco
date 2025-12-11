package com.example.ProyectoWebSpring.Api;

import com.example.ProyectoWebSpring.Repositorio.UsuarioRepositorio;
import com.example.ProyectoWebSpring.Modelo.Usuario;
import com.example.ProyectoWebSpring.Util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder; // AÑADIDO
import org.springframework.web.bind.annotation.*;
import java.util.List;


class AuthRequest {
    private String username;
    private String password;
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

class AuthResponse {
    private final String jwt;
    public AuthResponse(String jwt) { this.jwt = jwt; }
    public String getJwt() { return jwt; }
}


@RestController
@RequestMapping("/api/usuarios")
public class UsuarioApi {

    @Autowired private UsuarioRepositorio usuarioRepositorio;
    @Autowired private UserDetailsService userDetailsService;
    @Autowired private JwtUtil jwtUtil;
    //  INYECTAR ENCRIPTADOR
    @Autowired private PasswordEncoder passwordEncoder;

    // Registrar usuario (usando Username y BCrypt)
    @PostMapping("/registrar")
    public ResponseEntity<String> registrarUsuario(@RequestBody Usuario usuario) {
        if (usuarioRepositorio.findByUsername(usuario.getUsername()) != null) {
            return ResponseEntity.badRequest().body(" El usuario ya existe");
        }

        //  Encriptar contraseña para API REST
        String encodedPassword = passwordEncoder.encode(usuario.getPassword());
        usuario.setPassword(encodedPassword);

        usuario.setRol("USER");
        if (usuario.getCorreo() == null) usuario.setCorreo(usuario.getUsername() + "@temp.com");

        usuarioRepositorio.save(usuario);

        return ResponseEntity.ok(" Usuario registrado con éxito");
    }

    //  ENDPOINT DE AUTENTICACIÓN CON JWT
    @PostMapping("/auth")
    public ResponseEntity<?> createAuthenticationToken(@RequestBody AuthRequest authRequest) {

        final UserDetails userDetails;
        try {
            userDetails = userDetailsService.loadUserByUsername(authRequest.getUsername());
        } catch (Exception e) {
            return ResponseEntity.status(401).body("{\"error\": \"Usuario no encontrado\"}");
        }

        // 2. Validar contraseña hasheada (BCrypt)
        if (!passwordEncoder.matches(authRequest.getPassword(), userDetails.getPassword())) {
            return ResponseEntity.status(401).body("{\"error\": \"Contraseña incorrecta\"}");
        }

        // 3. Generación del token
        final String jwt = jwtUtil.generateToken(userDetails);

        return ResponseEntity.ok(new AuthResponse(jwt));
    }

    @GetMapping
    public ResponseEntity<?> listarUsuarios() {
        return ResponseEntity.ok((List<Usuario>) usuarioRepositorio.findAll());
    }
}