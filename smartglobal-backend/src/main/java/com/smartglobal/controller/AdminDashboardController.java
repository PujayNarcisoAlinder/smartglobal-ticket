package com.smartglobal.controller;

import com.smartglobal.model.Usuario;
import com.smartglobal.model.Ticket;
import com.smartglobal.service.UsuarioService;
import com.smartglobal.service.TicketService;
import com.smartglobal.service.CategoriaTicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:3000")
public class AdminDashboardController {
    
    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private TicketService ticketService;
    
    @Autowired
    private CategoriaTicketService categoriaTicketService;
    
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard() {
        // Estadísticas de usuarios
        List<Usuario> todosUsuarios = usuarioService.findAll();
        long totalUsuarios = todosUsuarios.size();
        long totalAgentes = todosUsuarios.stream().filter(u -> u.getRol().equals("AGENTE")).count();
        long totalClientes = todosUsuarios.stream().filter(u -> u.getRol().equals("USER")).count();
        
        // Estadísticas de tickets
        Long abiertos = ticketService.countByEstado("ABIERTO");
        Long enProceso = ticketService.countByEstado("EN_PROCESO");
        Long resueltos = ticketService.countByEstado("RESUELTO");
        Long totalTickets = abiertos + enProceso + resueltos;
        
        // Tickets por categoría
        List<Ticket> todosTickets = ticketService.findAll();
        Map<String, Long> ticketsPorCategoria = todosTickets.stream()
                .collect(Collectors.groupingBy(
                    t -> t.getCategoriaTicket() != null ? t.getCategoriaTicket().getNombre() : "Sin Categoría",
                    Collectors.counting()
                ));
        
        // Agentes con más tickets resueltos
        Map<String, Long> agentesEficiencia = todosTickets.stream()
                .filter(t -> t.getEstado().equals("RESUELTO") && t.getAgenteAsignado() != null)
                .collect(Collectors.groupingBy(
                    t -> t.getAgenteAsignado().getNombre(),
                    Collectors.counting()
                ));
        
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("estadisticasUsuarios", Map.of(
            "total", totalUsuarios,
            "agentes", totalAgentes,
            "clientes", totalClientes
        ));
        dashboard.put("estadisticasTickets", Map.of(
            "total", totalTickets,
            "abiertos", abiertos,
            "enProceso", enProceso,
            "resueltos", resueltos
        ));
        dashboard.put("ticketsPorCategoria", ticketsPorCategoria);
        dashboard.put("agentesEficiencia", agentesEficiencia);
        dashboard.put("ticketsRecientes", todosTickets.stream().limit(5).toList());
        dashboard.put("usuariosRecientes", todosUsuarios.stream()
                .sorted((u1, u2) -> u2.getFechaRegistro().compareTo(u1.getFechaRegistro()))
                .limit(5)
                .toList());
        
        return ResponseEntity.ok(dashboard);
    }
    
    @GetMapping("/usuarios")
    public ResponseEntity<?> gestionarUsuarios() {
        List<Usuario> usuarios = usuarioService.findAll();
        return ResponseEntity.ok(usuarios);
    }
    
    @PutMapping("/usuario/{userId}/rol")
    public ResponseEntity<?> cambiarRolUsuario(@PathVariable Long userId, 
                                             @RequestBody Map<String, String> request) {
        String nuevoRol = request.get("rol");
        var usuarioOpt = usuarioService.findById(userId);
        
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Usuario usuario = usuarioOpt.get();
        usuario.setRol(nuevoRol);
        usuarioService.save(usuario);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Rol actualizado correctamente",
            "usuario", usuario
        ));
    }
    
    @PutMapping("/usuario/{userId}/estado")
    public ResponseEntity<?> cambiarEstadoUsuario(@PathVariable Long userId,
                                                @RequestBody Map<String, Boolean> request) {
        Boolean activo = request.get("activo");
        var usuarioOpt = usuarioService.findById(userId);
        
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Usuario usuario = usuarioOpt.get();
        usuario.setActivo(activo);
        usuarioService.save(usuario);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Estado actualizado correctamente",
            "usuario", usuario
        ));
    }
    
    @GetMapping("/reportes")
    public ResponseEntity<?> generarReportes() {
        // Aquí puedes agregar más reportes específicos
        return ResponseEntity.ok(Map.of(
            "message", "Módulo de reportes - En desarrollo"
        ));
    }
}