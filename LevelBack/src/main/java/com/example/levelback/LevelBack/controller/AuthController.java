package com.example.levelback.LevelBack.controller;

import com.example.levelback.LevelBack.model.Usuario;
import com.example.levelback.LevelBack.model.TipoUsuario;
import com.example.levelback.LevelBack.repository.TipoUsuarioRepository;
import com.example.levelback.LevelBack.security.jwt.JwtUtil;
import com.example.levelback.LevelBack.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v2/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private TipoUsuarioRepository tipoUsuarioRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // --- LOGIN ---
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciales) {
        String correo = credenciales.get("correo");
        String contraseña = credenciales.get("contraseña");

        try {
            // Esto valida correo y contraseña encriptada automáticamente
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(correo, contraseña)
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Credenciales incorrectas"));
        }

        // Si pasa, generamos el token
        final UserDetails userDetails = userDetailsService.loadUserByUsername(correo);
        final String jwt = jwtUtil.generateToken(userDetails);
        
        return ResponseEntity.ok(Map.of("jwt", jwt));
    }

    // --- REGISTRO (Opcional si usas UsuarioController, pero recomendado aquí) ---
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Usuario usuario) {
        if (usuarioService.findByCorreo(usuario.getCorreo()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("El correo ya existe");
        }

        // Encriptar contraseña
        usuario.setContraseña(passwordEncoder.encode(usuario.getContraseña()));
        
        // Asignar rol por defecto (CLIENTE) si no viene
        if (usuario.getTipoUsuario() == null) {
            TipoUsuario cliente = tipoUsuarioRepository.findByNombre("CLIENTE").stream().findFirst().orElse(null);
            if(cliente != null) usuario.setTipoUsuario(cliente);
        }

        usuarioService.save(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Usuario registrado"));
    }
}