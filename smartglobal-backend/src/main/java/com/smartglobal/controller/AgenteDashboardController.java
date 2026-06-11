package com.smartglobal.controller;

import com.smartglobal.model.Ticket;
import com.smartglobal.model.Usuario;
import com.smartglobal.service.TicketService;
import com.smartglobal.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/agente")
@CrossOrigin(origins = "http://localhost:3000")
public class AgenteDashboardController {
    
    @Autowired
    private TicketService ticketService;
    
    @Autowired
    private UsuarioService usuarioService;
    
    @GetMapping("/dashboard/{agenteId}")
    public ResponseEntity<?> getDashboard(@PathVariable Long agenteId) {
        Optional<Usuario> agenteOpt = usuarioService.findById(agenteId);
        if (agenteOpt.isEmpty() || !agenteOpt.get().getRol().equals("AGENTE")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Agente no encontrado"));
        }
        
        // Tickets asignados al agente
        List<Ticket> ticketsAsignados = ticketService.findByAgenteAsignadoId(agenteId);
        List<Ticket> ticketsAbiertos = ticketsAsignados.stream()
                .filter(t -> t.getEstado().equals("ABIERTO"))
                .toList();
        List<Ticket> ticketsEnProceso = ticketsAsignados.stream()
                .filter(t -> t.getEstado().equals("EN_PROCESO"))
                .toList();
        List<Ticket> ticketsResueltos = ticketsAsignados.stream()
                .filter(t -> t.getEstado().equals("RESUELTO"))
                .toList();
        
        // Estadísticas
        Map<String, Object> estadisticas = new HashMap<>();
        estadisticas.put("totalAsignados", ticketsAsignados.size());
        estadisticas.put("abiertos", ticketsAbiertos.size());
        estadisticas.put("enProceso", ticketsEnProceso.size());
        estadisticas.put("resueltos", ticketsResueltos.size());
        
        Map<String, Object> response = new HashMap<>();
        response.put("estadisticas", estadisticas);
        response.put("ticketsRecientes", ticketsAsignados.stream().limit(10).toList());
        response.put("ticketsAbiertos", ticketsAbiertos);
        response.put("agente", agenteOpt.get());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/tickets/{agenteId}")
    public ResponseEntity<?> getTicketsAgente(@PathVariable Long agenteId,
                                            @RequestParam(required = false) String estado) {
        List<Ticket> tickets;
        
        if (estado != null && !estado.isEmpty()) {
            // Filtrar por estado específico
            tickets = ticketService.findByAgenteAsignadoId(agenteId).stream()
                    .filter(t -> t.getEstado().equals(estado))
                    .toList();
        } else {
            // Todos los tickets del agente
            tickets = ticketService.findByAgenteAsignadoId(agenteId);
        }
        
        return ResponseEntity.ok(tickets);
    }
    
    @PutMapping("/ticket/{ticketId}/asignar/{agenteId}")
    public ResponseEntity<?> asignarTicket(@PathVariable Long ticketId, 
                                         @PathVariable Long agenteId) {
        Optional<Ticket> ticketOpt = ticketService.findById(ticketId);
        Optional<Usuario> agenteOpt = usuarioService.findById(agenteId);
        
        if (ticketOpt.isEmpty() || agenteOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Ticket ticket = ticketOpt.get();
        ticket.setAgenteAsignado(agenteOpt.get());
        ticket.setEstado("EN_PROCESO");
        
        Ticket ticketActualizado = ticketService.save(ticket);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Ticket asignado correctamente",
            "ticket", ticketActualizado
        ));
    }
    
    @PutMapping("/ticket/{ticketId}/estado")
    public ResponseEntity<?> cambiarEstadoTicket(@PathVariable Long ticketId,
                                               @RequestBody Map<String, String> request) {
        String nuevoEstado = request.get("estado");
        Optional<Ticket> ticketOpt = ticketService.findById(ticketId);
        
        if (ticketOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Ticket ticket = ticketOpt.get();
        ticket.setEstado(nuevoEstado);
        
        if (nuevoEstado.equals("RESUELTO")) {
            ticket.setFechaCierre(java.time.LocalDateTime.now());
        }
        
        Ticket ticketActualizado = ticketService.save(ticket);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Estado actualizado correctamente",
            "ticket", ticketActualizado
        ));
    }
    
    @GetMapping("/tickets/sin-asignar")
    public ResponseEntity<?> getTicketsSinAsignar() {
        List<Ticket> todosTickets = ticketService.findAll();
        List<Ticket> ticketsSinAsignar = todosTickets.stream()
                .filter(t -> t.getAgenteAsignado() == null && t.getEstado().equals("ABIERTO"))
                .toList();
        
        return ResponseEntity.ok(ticketsSinAsignar);
    }
}