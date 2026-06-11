package com.smartglobal.controller;

import com.smartglobal.model.Ticket;
import com.smartglobal.service.TicketService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;
import java.io.ByteArrayInputStream;

import java.util.HashMap;
import java.util.Map;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;

@RestController
@RequestMapping("/api/tickets")

public class TicketController {
    
    @Autowired
    private TicketService ticketService;
    
    @GetMapping
    public List<Ticket> getAllTickets() {
        return ticketService.findAll();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicketById(@PathVariable Long id) {
        Optional<Ticket> ticket = ticketService.findById(id);
        return ticket.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public Ticket createTicket(@RequestBody Ticket ticket) {
        return ticketService.save(ticket);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Ticket> updateTicket(@PathVariable Long id, @RequestBody Ticket ticketDetails) {
        Optional<Ticket> ticketOpt = ticketService.findById(id);
        if (ticketOpt.isPresent()) {
            Ticket ticket = ticketOpt.get();
            ticket.setTitulo(ticketDetails.getTitulo());
            ticket.setDescripcion(ticketDetails.getDescripcion());
            ticket.setCategoriaTicket(ticketDetails.getCategoriaTicket());
            ticket.setPrioridad(ticketDetails.getPrioridad());
            ticket.setEstado(ticketDetails.getEstado());
            ticket.setAgenteAsignado(ticketDetails.getAgenteAsignado());
            return ResponseEntity.ok(ticketService.save(ticket));
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicket(@PathVariable Long id) {
        if (ticketService.findById(id).isPresent()) {
            ticketService.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/usuario/{usuarioId}")
    public List<Ticket> getTicketsByUsuario(@PathVariable Long usuarioId) {
        return ticketService.findByUsuarioId(usuarioId);
    }
    
    @GetMapping("/estado/{estado}")
    public List<Ticket> getTicketsByEstado(@PathVariable String estado) {
        return ticketService.findByEstado(estado);
    }
    
    @GetMapping("/estadisticas")
    public ResponseEntity<?> getEstadisticas() {
        Long abiertos = ticketService.countByEstado("ABIERTO");
        Long enProceso = ticketService.countByEstado("EN_PROCESO");
        Long resueltos = ticketService.countByEstado("RESUELTO");
        
        Map<String, Object> estadisticas = new HashMap<>();
        estadisticas.put("abiertos", abiertos);
        estadisticas.put("enProceso", enProceso);
        estadisticas.put("resueltos", resueltos);
        estadisticas.put("total", abiertos + enProceso + resueltos);
        
        return ResponseEntity.ok(estadisticas);
    }


    @GetMapping("/export/excel")
    public ResponseEntity<InputStreamResource> exportTicketsExcel() {
        ByteArrayInputStream excel = ticketService.exportToExcel();

        if (excel == null) {
            return ResponseEntity.internalServerError().build();
        }

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=tickets.xls");

        return ResponseEntity
                .ok()
                .headers(headers)
                .body(new InputStreamResource(excel));
    }

}