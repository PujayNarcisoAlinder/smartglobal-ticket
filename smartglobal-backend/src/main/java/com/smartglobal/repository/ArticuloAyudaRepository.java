package com.smartglobal.repository;

import com.smartglobal.model.ArticuloAyuda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ArticuloAyudaRepository extends JpaRepository<ArticuloAyuda, Long> {
    
    List<ArticuloAyuda> findByActivoTrueOrderByVecesUtilDesc();
    
    List<ArticuloAyuda> findByCategoriaAndActivoTrue(String categoria);
    
    @Query("SELECT a FROM ArticuloAyuda a WHERE a.activo = true AND " +
           "(LOWER(a.titulo) LIKE LOWER(CONCAT('%', :busqueda, '%')) OR " +
           "LOWER(a.contenido) LIKE LOWER(CONCAT('%', :busqueda, '%')) OR " +
           "LOWER(a.etiquetas) LIKE LOWER(CONCAT('%', :busqueda, '%')))")
    List<ArticuloAyuda> buscar(@Param("busqueda") String busqueda);
    
    @Modifying
    @Query("UPDATE ArticuloAyuda a SET a.vecesVisitado = a.vecesVisitado + 1 WHERE a.id = :id")
    void incrementarVisitas(@Param("id") Long id);
    
    @Modifying
    @Query("UPDATE ArticuloAyuda a SET a.vecesUtil = a.vecesUtil + 1 WHERE a.id = :id")
    void marcarComoUtil(@Param("id") Long id);
}