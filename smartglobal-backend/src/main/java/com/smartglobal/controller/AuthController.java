package com.smartglobal.controller;

import com.smartglobal.model.Usuario;
import com.smartglobal.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {
    
    @Autowired
    private UsuarioService usuarioService;
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");
        
        Optional<Usuario> usuarioOpt = usuarioService.findByEmail(email);
        
        if (usuarioOpt.isPresent() && usuarioService.validarCredenciales(email, password)) {
            Usuario usuario = usuarioOpt.get();
            
            if (!usuario.isActivo()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Cuenta desactivada");
                return ResponseEntity.status(403).body(response);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("user", usuario);
            response.put("role", usuario.getRol());
            response.put("message", "Login exitoso");
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Credenciales incorrectas");
            return ResponseEntity.status(401).body(response);
        }
    }
    
    @PostMapping("/register")
public ResponseEntity<?> register(@RequestBody Map<String, String> userData) {

    String email = userData.get("email");
    String password = userData.get("password");
    String nombre = userData.get("nombre");
    String rol = userData.get("rol");
    String empresa = userData.get("empresa");
    String telefono = userData.get("telefono"); // ← NUEVO DATO

    // =============================
    // VALIDACIONES DE SEGURIDAD
    // =============================

    // Validar nombre (solo letras y espacios)
    if (nombre == null || !nombre.matches("^[a-zA-ZÁÉÍÓÚáéíóúÑñ ]+$")) {
        return ResponseEntity.badRequest().body(Map.of(
            "success", false,
            "message", "El nombre solo puede contener letras"
        ));
    }

    // Validar teléfono (exactamente 9 dígitos)
    if (telefono == null || !telefono.matches("^[0-9]{9}$")) {
        return ResponseEntity.badRequest().body(Map.of(
            "success", false,
            "message", "El teléfono debe contener exactamente 9 dígitos"
        ));
    }

    // Validar email (contener '@')
    if (email == null || !email.contains("@")) {
        return ResponseEntity.badRequest().body(Map.of(
            "success", false,
            "message", "El email debe contener un '@'"
        ));
    }

    // Validar que el email no exista ya
    if (usuarioService.findByEmail(email).isPresent()) {
        return ResponseEntity.badRequest().body(Map.of(
            "success", false,
            "message", "El email ya está registrado"
        ));
    }

    // Validar contraseña mínima
    if (password == null || password.length() < 6) {
        return ResponseEntity.badRequest().body(Map.of(
            "success", false,
            "message", "La contraseña debe tener al menos 6 caracteres"
        ));
    }

    // Rol por defecto
    if (rol == null || (!rol.equals("USER") && !rol.equals("AGENTE") && !rol.equals("ADMIN"))) {
        rol = "USER";
    }

    // Crear usuario válido
    Usuario usuario = new Usuario();
    usuario.setEmail(email);
    usuario.setPassword(password);
    usuario.setNombre(nombre);
    usuario.setRol(rol);
    usuario.setEmpresa(empresa);
    usuario.setTelefono(telefono); // ← IMPORTANTE
    usuario.setActivo(true);

    Usuario usuarioGuardado = usuarioService.save(usuario);

    return ResponseEntity.ok(Map.of(
        "success", true,
        "user", usuarioGuardado,
        "message", "Registro exitoso"
    ));
}

    
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestHeader String email) {
        Optional<Usuario> usuarioOpt = usuarioService.findByEmail(email);
        if (usuarioOpt.isPresent()) {
            return ResponseEntity.ok(usuarioOpt.get());
        }
        return ResponseEntity.notFound().build();
    }
}