package com.smartglobal.repository;

import com.smartglobal.model.ContactoSoporte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ContactoSoporteRepository extends JpaRepository<ContactoSoporte, Long> {
    List<ContactoSoporte> findByActivoTrueOrderByPrioridadAsc();
}