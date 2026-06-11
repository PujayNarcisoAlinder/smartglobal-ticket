package com.smartglobal.repository;

import com.smartglobal.model.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    
    // Obtener todas las notificaciones de un usuario ordenadas por fecha (más recientes primero)
    List<Notificacion> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);
    
    // Obtener solo las no leídas de un usuario
    List<Notificacion> findByUsuarioIdAndLeidaFalseOrderByFechaCreacionDesc(Long usuarioId);
    
    // Contar notificaciones no leídas
    @Query("SELECT COUNT(n) FROM Notificacion n WHERE n.usuario.id = :usuarioId AND n.leida = false")
    Long countByUsuarioIdAndLeidaFalse(@Param("usuarioId") Long usuarioId);
    
    // Marcar todas como leídas (usando @Modifying para UPDATE queries)
    @Modifying
    @Transactional
    @Query("UPDATE Notificacion n SET n.leida = true WHERE n.usuario.id = :usuarioId AND n.leida = false")
    int markAllAsReadByUsuarioId(@Param("usuarioId") Long usuarioId);
}