package com.smartglobal.repository;

import com.smartglobal.model.CategoriaTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CategoriaTicketRepository extends JpaRepository<CategoriaTicket, Long> {
    List<CategoriaTicket> findByActivaTrue();
    Optional<CategoriaTicket> findByNombre(String nombre);
}