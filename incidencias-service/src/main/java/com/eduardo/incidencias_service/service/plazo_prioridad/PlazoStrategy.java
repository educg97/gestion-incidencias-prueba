package com.eduardo.incidencias_service.service.plazo_prioridad;

import java.time.LocalDateTime;

import com.eduardo.incidencias_service.model.PrioridadIncidencia;

public interface PlazoStrategy {
	PrioridadIncidencia prioridadIncidencia();
	LocalDateTime calcularFechaLimite(LocalDateTime fechaCreacionIncidencia);
}
