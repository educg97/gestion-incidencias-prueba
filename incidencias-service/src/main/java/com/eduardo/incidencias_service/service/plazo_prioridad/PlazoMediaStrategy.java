package com.eduardo.incidencias_service.service.plazo_prioridad;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.eduardo.incidencias_service.model.PrioridadIncidencia;

@Component
public class PlazoMediaStrategy implements PlazoStrategy {
	public PrioridadIncidencia prioridadIncidencia() { return PrioridadIncidencia.MEDIA; }
    public LocalDateTime calcularFechaLimite(LocalDateTime fechaCreacionIncidencia) {
        return fechaCreacionIncidencia.plusHours(24);
    }
}
