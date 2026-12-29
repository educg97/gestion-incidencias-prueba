package com.eduardo.incidencias_service.event;

import java.time.LocalDateTime;
import java.util.UUID;

import com.eduardo.incidencias_service.model.EstadoIncidencia;
import com.eduardo.incidencias_service.model.Incidencia;

public record IncidenciaEvento(
		UUID eventoId, 
		TipoEventoIncidencia tipoEvento,
        Long incidenciaId, 
        String titulo, 
        String usuario, 
        String tecnico,
        EstadoIncidencia estado,
        LocalDateTime fecha
) {

    public static IncidenciaEvento constructorDesdeTipoEIncidencia(TipoEventoIncidencia tipo, Incidencia i) {
        return new IncidenciaEvento(UUID.randomUUID(), tipo, i.getId(), i.getTitulo(), i.getUsuario(), i.getTecnico(), i.getEstado(), LocalDateTime.now());
    }
}