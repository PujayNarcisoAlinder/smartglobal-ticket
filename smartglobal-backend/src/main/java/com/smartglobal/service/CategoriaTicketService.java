package com.smartglobal.service;

import com.smartglobal.model.CategoriaTicket;
import com.smartglobal.repository.CategoriaTicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CategoriaTicketService {
    
    @Autowired
    private CategoriaTicketRepository categoriaTicketRepository;
    
    public List<CategoriaTicket> findAll() {
        return categoriaTicketRepository.findAll();
    }
    
    public Optional<CategoriaTicket> findById(Long id) {
        return categoriaTicketRepository.findById(id);
    }
    
    public CategoriaTicket save(CategoriaTicket categoria) {
        return categoriaTicketRepository.save(categoria);
    }
    
    public void deleteById(Long id) {
        categoriaTicketRepository.deleteById(id);
    }
    
    public List<CategoriaTicket> findByActivaTrue() {
        return categoriaTicketRepository.findByActivaTrue();
    }
    
    public Optional<CategoriaTicket> findByNombre(String nombre) {
        return categoriaTicketRepository.findByNombre(nombre);
    }
}