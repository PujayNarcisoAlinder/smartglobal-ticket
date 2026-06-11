package com.smartglobal.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "categorias_ticket")
@Data
public class CategoriaTicket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String nombre;
    
    private String descripcion;
    
    private String icono;
    
    private String color;
    
    private boolean activa = true;
}