package com.smartglobal.dto;

import lombok.Data;

@Data
public class NotificacionDTO {
    private Long ticketId;
    private Long agenteId;
    private String mensaje;
    private boolean urgente;
}