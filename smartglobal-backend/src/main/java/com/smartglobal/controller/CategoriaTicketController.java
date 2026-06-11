package com.smartglobal.controller;

import com.smartglobal.model.CategoriaTicket;
import com.smartglobal.service.CategoriaTicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = "http://localhost:3000")
public class CategoriaTicketController {
    
    @Autowired
    private CategoriaTicketService categoriaTicketService;
    
    @GetMapping
    public List<CategoriaTicket> getAllCategorias() {
        return categoriaTicketService.findAll();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaTicket> getCategoriaById(@PathVariable Long id) {
        Optional<CategoriaTicket> categoria = categoriaTicketService.findById(id);
        return categoria.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public CategoriaTicket createCategoria(@RequestBody CategoriaTicket categoria) {
        return categoriaTicketService.save(categoria);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaTicket> updateCategoria(@PathVariable Long id, @RequestBody CategoriaTicket categoriaDetails) {
        Optional<CategoriaTicket> categoriaOpt = categoriaTicketService.findById(id);
        if (categoriaOpt.isPresent()) {
            CategoriaTicket categoria = categoriaOpt.get();
            categoria.setNombre(categoriaDetails.getNombre());
            categoria.setDescripcion(categoriaDetails.getDescripcion());
            categoria.setIcono(categoriaDetails.getIcono());
            categoria.setColor(categoriaDetails.getColor());
            categoria.setActiva(categoriaDetails.isActiva());
            return ResponseEntity.ok(categoriaTicketService.save(categoria));
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategoria(@PathVariable Long id) {
        if (categoriaTicketService.findById(id).isPresent()) {
            categoriaTicketService.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/activas")
    public List<CategoriaTicket> getCategoriasActivas() {
        return categoriaTicketService.findByActivaTrue();
    }
}