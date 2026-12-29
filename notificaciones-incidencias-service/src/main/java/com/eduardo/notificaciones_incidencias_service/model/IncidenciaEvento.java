package com.eduardo.notificaciones_incidencias_service.model;

import java.time.LocalDateTime;
import java.util.UUID;

public record IncidenciaEvento (
	UUID eventoId, 
	String tipoEvento,
    Long incidenciaId, 
    String titulo, 
    String usuario, 
    String tecnico,
    String estado,
    LocalDateTime fecha
) {}