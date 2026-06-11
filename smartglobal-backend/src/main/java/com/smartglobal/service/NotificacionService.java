package com.smartglobal.service;

import com.smartglobal.dto.NotificacionDTO;
import com.smartglobal.model.Notificacion;
import com.smartglobal.model.Ticket;
import com.smartglobal.model.Usuario;
import com.smartglobal.repository.NotificacionRepository;
import com.smartglobal.repository.TicketRepository;
import com.smartglobal.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final TicketRepository ticketRepository;
    private final UsuarioRepository usuarioRepository;

    public NotificacionService(NotificacionRepository notificacionRepository, 
                             TicketRepository ticketRepository,
                             UsuarioRepository usuarioRepository) {
        this.notificacionRepository = notificacionRepository;
        this.ticketRepository = ticketRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Notificacion crearNotificacion(NotificacionDTO notificacionDTO) {
        // Obtener el ticket
        Ticket ticket = ticketRepository.findById(notificacionDTO.getTicketId())
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado con ID: " + notificacionDTO.getTicketId()));
        
        // Obtener el agente
        Usuario agente = usuarioRepository.findById(notificacionDTO.getAgenteId())
                .orElseThrow(() -> new RuntimeException("Agente no encontrado con ID: " + notificacionDTO.getAgenteId()));
        
        // El usuario es el dueño del ticket
        Usuario usuario = ticket.getUsuario();
        if (usuario == null) {
            throw new RuntimeException("El ticket no tiene usuario asignado");
        }
        
        // Crear y guardar la notificación
        Notificacion notificacion = new Notificacion(
            usuario, 
            ticket, 
            agente, 
            notificacionDTO.getMensaje(), 
            notificacionDTO.isUrgente()
        );
        
        return notificacionRepository.save(notificacion);
    }

    public List<Notificacion> obtenerNotificacionesUsuario(Long usuarioId) {
        return notificacionRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
    }

    public List<Notificacion> obtenerNotificacionesNoLeidas(Long usuarioId) {
        return notificacionRepository.findByUsuarioIdAndLeidaFalseOrderByFechaCreacionDesc(usuarioId);
    }

    public Long contarNotificacionesNoLeidas(Long usuarioId) {
        return notificacionRepository.countByUsuarioIdAndLeidaFalse(usuarioId);
    }

    @Transactional
    public void marcarTodasComoLeidas(Long usuarioId) {
        notificacionRepository.markAllAsReadByUsuarioId(usuarioId);
    }

    @Transactional
    public void marcarComoLeida(Long notificacionId) {
        Notificacion notificacion = notificacionRepository.findById(notificacionId)
                .orElseThrow(() -> new RuntimeException("Notificación no encontrada con ID: " + notificacionId));
        notificacion.setLeida(true);
        notificacionRepository.save(notificacion);
    }
}