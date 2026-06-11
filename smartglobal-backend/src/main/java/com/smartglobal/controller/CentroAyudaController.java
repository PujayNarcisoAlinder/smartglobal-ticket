package com.smartglobal.controller;

import com.smartglobal.model.ArticuloAyuda;
import com.smartglobal.model.ContactoSoporte;
import com.smartglobal.service.CentroAyudaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/centro-ayuda")
@CrossOrigin
public class CentroAyudaController {
    
    @Autowired
    private CentroAyudaService centroAyudaService;
    
    @GetMapping("/articulos/populares")
    public ResponseEntity<List<ArticuloAyuda>> getArticulosPopulares() {
        try {
            System.out.println("🎯 GET /articulos/populares - INICIANDO");
            List<ArticuloAyuda> articulos = centroAyudaService.getArticulosPopulares();
            System.out.println("✅ Artículos encontrados: " + articulos.size());
            return ResponseEntity.ok(articulos);
        } catch (Exception e) {
            System.err.println("❌ ERROR en /articulos/populares: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/articulos/buscar")
    public ResponseEntity<List<ArticuloAyuda>> buscarArticulos(@RequestParam String q) {
        try {
            System.out.println("🎯 GET /articulos/buscar - Búsqueda: " + q);
            if (q == null || q.trim().isEmpty()) {
                return ResponseEntity.ok(List.of());
            }
            List<ArticuloAyuda> articulos = centroAyudaService.buscarArticulos(q.trim());
            return ResponseEntity.ok(articulos);
        } catch (Exception e) {
            System.err.println("❌ ERROR en /articulos/buscar: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/articulos/{id}")
    public ResponseEntity<ArticuloAyuda> getArticulo(@PathVariable Long id) {
        try {
            System.out.println("🎯 GET /articulos/" + id);
            ArticuloAyuda articulo = centroAyudaService.getArticulo(id);
            if (articulo != null) {
                centroAyudaService.incrementarVisitas(id);
                return ResponseEntity.ok(articulo);
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            System.err.println("❌ ERROR en /articulos/" + id + ": " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/articulos/{id}/util")
    public ResponseEntity<Void> marcarComoUtil(@PathVariable Long id) {
        try {
            System.out.println("🎯 POST /articulos/" + id + "/util");
            centroAyudaService.marcarComoUtil(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            System.err.println("❌ ERROR en /articulos/" + id + "/util: " + e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/contacto")
    public ResponseEntity<List<ContactoSoporte>> getContactoSoporte() {
        try {
            System.out.println("🎯 GET /contacto - INICIANDO");
            List<ContactoSoporte> contactos = centroAyudaService.getContactoSoporte();
            System.out.println("✅ Contactos encontrados: " + contactos.size());
            return ResponseEntity.ok(contactos);
        } catch (Exception e) {
            System.err.println("❌ ERROR en /contacto: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/articulos/categoria/{categoria}")
    public ResponseEntity<List<ArticuloAyuda>> getArticulosPorCategoria(@PathVariable String categoria) {
        try {
            System.out.println("🎯 GET /articulos/categoria/" + categoria);
            List<ArticuloAyuda> articulos = centroAyudaService.getArticulosPorCategoria(categoria);
            return ResponseEntity.ok(articulos);
        } catch (Exception e) {
            System.err.println("❌ ERROR en /articulos/categoria/" + categoria + ": " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
}