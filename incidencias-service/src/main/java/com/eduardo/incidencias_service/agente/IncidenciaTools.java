package com.eduardo.incidencias_service.agente;

import java.util.List;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import com.eduardo.incidencias_service.dto.IncidenciaResponse;
import com.eduardo.incidencias_service.service.IncidenciaService;

@Component
public class IncidenciaTools {
    private final IncidenciaService service;

    public IncidenciaTools(IncidenciaService service) {
        this.service = service;
    }

    @Tool(description = "Lista todas las incidencias con su estado, prioridad, técnico y fecha límite")
    public List<IncidenciaResponse> listarIncidencias() {
        return service.obtenerIncidencias().stream()
                .map(IncidenciaResponse::fromEntity).toList();
    }

    @Tool(description = "Devuelve el detalle de una incidencia a partir de su id")
    public IncidenciaResponse consultarIncidencia(
            @ToolParam(description = "Id numérico de la incidencia") Long id) {
        return IncidenciaResponse.fromEntity(service.obtenerIncidencia(id));
    }
}