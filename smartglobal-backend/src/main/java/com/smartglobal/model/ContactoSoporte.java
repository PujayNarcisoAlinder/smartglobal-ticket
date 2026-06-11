package com.smartglobal.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "contacto_soporte")
@Data
public class ContactoSoporte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String tipo; 
    
    @Column(nullable = false)
    private String valor;
    
    private String descripcion;
    
    @Column(name = "horario_atencion")
    private String horarioAtencion;
    
    private Integer prioridad = 1;
    
    private boolean activo = true;
}