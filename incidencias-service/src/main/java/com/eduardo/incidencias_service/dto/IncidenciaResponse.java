package com.eduardo.incidencias_service.dto;

import java.time.LocalDateTime;

import com.eduardo.incidencias_service.model.EstadoIncidencia;
import com.eduardo.incidencias_service.model.Incidencia;
import com.eduardo.incidencias_service.model.PrioridadIncidencia;

public record IncidenciaResponse(
    Long id,
    String titulo,
    String descripcion,
    PrioridadIncidencia prioridad,
    EstadoIncidencia estado,
    String usuario,
    String tecnico,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaLimite,
    LocalDateTime fechaResolucion
) {

    public static IncidenciaResponse fromEntity(Incidencia incidencia) {
        return new IncidenciaResponse(
            incidencia.getId(),
            incidencia.getTitulo(),
            incidencia.getDescripcion(),
            incidencia.getPrioridad(),
            incidencia.getEstado(),
            incidencia.getUsuario(),
            incidencia.getTecnico(),
            incidencia.getFechaCreacion(),
            incidencia.getFechaLimite(),
            incidencia.getFechaResolucion()
        );
    }
}