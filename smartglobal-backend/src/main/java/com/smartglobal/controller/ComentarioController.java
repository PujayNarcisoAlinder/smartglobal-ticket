package com.smartglobal.controller;

import com.smartglobal.model.Comentario;
import com.smartglobal.service.ComentarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/comentarios")
@CrossOrigin(origins = "http://localhost:3000")
public class ComentarioController {
    
    @Autowired
    private ComentarioService comentarioService;
    
    @GetMapping
    public List<Comentario> getAllComentarios() {
        return comentarioService.findAll();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Comentario> getComentarioById(@PathVariable Long id) {
        Optional<Comentario> comentario = comentarioService.findById(id);
        return comentario.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public Comentario createComentario(@RequestBody Comentario comentario) {
        return comentarioService.save(comentario);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Comentario> updateComentario(@PathVariable Long id, @RequestBody Comentario comentarioDetails) {
        Optional<Comentario> comentarioOpt = comentarioService.findById(id);
        if (comentarioOpt.isPresent()) {
            Comentario comentario = comentarioOpt.get();
            comentario.setContenido(comentarioDetails.getContenido());
            return ResponseEntity.ok(comentarioService.save(comentario));
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComentario(@PathVariable Long id) {
        if (comentarioService.findById(id).isPresent()) {
            comentarioService.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/ticket/{ticketId}")
    public List<Comentario> getComentariosByTicket(@PathVariable Long ticketId) {
        return comentarioService.findByTicketId(ticketId);
    }
}