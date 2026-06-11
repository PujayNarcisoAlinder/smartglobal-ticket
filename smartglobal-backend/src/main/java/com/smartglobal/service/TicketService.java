package com.smartglobal.service;

import com.smartglobal.model.Ticket;
import com.smartglobal.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;


import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Cell;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

@Service
public class TicketService {
    
    @Autowired
    private TicketRepository ticketRepository;
    
    public List<Ticket> findAll() {
        return ticketRepository.findAllOrderByFechaCreacionDesc();
    }
    
    public Optional<Ticket> findById(Long id) {
        return ticketRepository.findById(id);
    }
    
    public Ticket save(Ticket ticket) {
        if (ticket.getId() == null) {
            String codigoAutomatico = generarCodigoTicket();
            ticket.setTitulo(codigoAutomatico);
            System.out.println("✅ Código automático generado: " + codigoAutomatico);
        }
        return ticketRepository.save(ticket);
    }

    private String generarCodigoTicket() {
        List<Ticket> todosLosTickets = ticketRepository.findAll();
        
        if (todosLosTickets.isEmpty()) {
            return "TICK-0001";
        }
        Long ultimoId = todosLosTickets.stream()
                .mapToLong(Ticket::getId)
                .max()
                .orElse(0L);
        return String.format("TICK-%04d", ultimoId + 1);
    }
    
    public void deleteById(Long id) {
        ticketRepository.deleteById(id);
    }
    
    public List<Ticket> findByUsuarioId(Long usuarioId) {
        return ticketRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
    }
    
    public List<Ticket> findByEstado(String estado) {
        return ticketRepository.findByEstadoOrderByFechaCreacionDesc(estado);
    }
    
    public Long countByEstado(String estado) {
        return ticketRepository.countByEstado(estado);
    }
    
    public List<Ticket> findByAgenteAsignadoId(Long agenteId) {
        return ticketRepository.findByAgenteAsignadoIdOrderByFechaCreacionDesc(agenteId);
    }



    public ByteArrayInputStream exportToExcel() {

        List<Ticket> tickets = ticketRepository.findAll();

        try (HSSFWorkbook workbook = new HSSFWorkbook(); 
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Tickets");

            // --------- ENCABEZADOS ---------
            Row header = sheet.createRow(0);

            String[] columnas = {
                "ID", "Título", "Descripción", "Prioridad", "Estado",
                "Usuario", "Agente Asignado", "Categoría",
                "Fecha Creación", "Fecha Actualización"
            };

            for (int i = 0; i < columnas.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(columnas[i]);
            }

            // --------- FILAS ---------
            int rowIndex = 1;

            for (Ticket t : tickets) {
                Row row = sheet.createRow(rowIndex++);

                row.createCell(0).setCellValue(t.getId());
                row.createCell(1).setCellValue(t.getTitulo());
                row.createCell(2).setCellValue(t.getDescripcion());
                row.createCell(3).setCellValue(t.getPrioridad());
                row.createCell(4).setCellValue(t.getEstado());

                row.createCell(5).setCellValue(
                    t.getUsuario() != null ? t.getUsuario().getNombre() : ""
                );
                row.createCell(6).setCellValue(
                    t.getAgenteAsignado() != null ? t.getAgenteAsignado().getNombre() : ""
                );
                row.createCell(7).setCellValue(
                    t.getCategoriaTicket() != null ? t.getCategoriaTicket().getNombre() : ""
                );

                row.createCell(8).setCellValue(
                    t.getFechaCreacion() != null ? t.getFechaCreacion().toString() : ""
                );
                row.createCell(9).setCellValue(
                    t.getFechaActualizacion() != null ? t.getFechaActualizacion().toString() : ""
                );
                row.createCell(10).setCellValue(
                    t.getFechaCierre() != null ? t.getFechaCierre().toString() : ""
                );
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}