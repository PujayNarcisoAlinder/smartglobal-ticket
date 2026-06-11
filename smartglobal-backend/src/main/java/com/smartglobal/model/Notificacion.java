package com.smartglobal.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "notificaciones")
@Data
public class Notificacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @ManyToOne
    @JoinColumn(name = "agente_id", nullable = false)
    private Usuario agente;

    @Column(columnDefinition = "TEXT")
    private String mensaje;

    private boolean leida = false;
    private boolean urgente = false;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    // Constructor para crear notificaciones fácilmente
    public Notificacion() {}

    public Notificacion(Usuario usuario, Ticket ticket, Usuario agente, String mensaje, boolean urgente) {
        this.usuario = usuario;
        this.ticket = ticket;
        this.agente = agente;
        this.mensaje = mensaje;
        this.urgente = urgente;
    }
}