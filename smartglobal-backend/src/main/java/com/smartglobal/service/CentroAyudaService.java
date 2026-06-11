package com.smartglobal.service;

import com.smartglobal.model.ArticuloAyuda;
import com.smartglobal.model.ContactoSoporte;
import com.smartglobal.repository.ArticuloAyudaRepository;
import com.smartglobal.repository.ContactoSoporteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CentroAyudaService {
    
    @Autowired
    private ArticuloAyudaRepository articuloRepository;
    
    @Autowired
    private ContactoSoporteRepository contactoSoporteRepository;
    
    public List<ArticuloAyuda> getArticulosPopulares() {
        try {
            System.out.println("🔍 Servicio: Buscando artículos populares...");
            
            // Método seguro que siempre funciona
            List<ArticuloAyuda> todos = articuloRepository.findAll();
            List<ArticuloAyuda> activos = todos.stream()
                .filter(art -> art.isActivo())
                .sorted(Comparator.comparing(ArticuloAyuda::getVecesUtil).reversed())
                .collect(Collectors.toList());
                
            System.out.println("✅ Artículos activos encontrados: " + activos.size());
            return activos;
            
        } catch (Exception e) {
            System.err.println("❌ ERROR en getArticulosPopulares: " + e.getMessage());
            // Devolver lista vacía en lugar de error
            return List.of();
        }
    }
    
    public List<ContactoSoporte> getContactoSoporte() {
        try {
            System.out.println("🔍 Servicio: Buscando contactos de soporte...");
            
            // Método seguro que siempre funciona
            List<ContactoSoporte> todos = contactoSoporteRepository.findAll();
            List<ContactoSoporte> activos = todos.stream()
                .filter(ContactoSoporte::isActivo)
                .sorted(Comparator.comparing(ContactoSoporte::getPrioridad))
                .collect(Collectors.toList());
                
            System.out.println("✅ Contactos activos encontrados: " + activos.size());
            return activos;
            
        } catch (Exception e) {
            System.err.println("❌ ERROR en getContactoSoporte: " + e.getMessage());
            // Devolver lista vacía en lugar de error
            return List.of();
        }
    }
    
    public List<ArticuloAyuda> buscarArticulos(String query) {
        try {
            return articuloRepository.buscar(query);
        } catch (Exception e) {
            System.err.println("❌ ERROR en buscarArticulos: " + e.getMessage());
            return List.of();
        }
    }
    
    public ArticuloAyuda getArticulo(Long id) {
        try {
            return articuloRepository.findById(id)
                    .filter(ArticuloAyuda::isActivo)
                    .orElse(null);
        } catch (Exception e) {
            System.err.println("❌ ERROR en getArticulo: " + e.getMessage());
            return null;
        }
    }
    
    public void incrementarVisitas(Long id) {
        try {
            articuloRepository.incrementarVisitas(id);
        } catch (Exception e) {
            System.err.println("❌ ERROR en incrementarVisitas: " + e.getMessage());
        }
    }
    
    public void marcarComoUtil(Long id) {
        try {
            articuloRepository.marcarComoUtil(id);
        } catch (Exception e) {
            System.err.println("❌ ERROR en marcarComoUtil: " + e.getMessage());
        }
    }
    
    public List<ArticuloAyuda> getArticulosPorCategoria(String categoria) {
        try {
            return articuloRepository.findByCategoriaAndActivoTrue(categoria);
        } catch (Exception e) {
            System.err.println("❌ ERROR en getArticulosPorCategoria: " + e.getMessage());
            return List.of();
        }
    }
}