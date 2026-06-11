package com.smartglobal.repository;

import com.smartglobal.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);
    List<Ticket> findByEstadoOrderByFechaCreacionDesc(String estado);
    List<Ticket> findByAgenteAsignadoIdOrderByFechaCreacionDesc(Long agenteId);
    
    @Query("SELECT t FROM Ticket t ORDER BY t.fechaCreacion DESC")
    List<Ticket> findAllOrderByFechaCreacionDesc();
    
    Long countByEstado(String estado);
}