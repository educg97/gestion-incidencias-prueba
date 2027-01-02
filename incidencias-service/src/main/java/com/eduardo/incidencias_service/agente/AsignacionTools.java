package com.eduardo.incidencias_service.agente;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class AsignacionTools {
    private final AccionesTools acciones;

    public AsignacionTools(AccionesTools acciones) {
        this.acciones = acciones;
    }

    // El modelo solo elige el TÉCNICO. El id de la incidencia lo pone
    // tu código en el ToolContext, que el modelo no ve ni puede cambiar
    @Tool(description = "Propone el técnico para la incidencia nueva. Requiere confirmación humana")
    public String proponerTecnico(String tecnico, ToolContext contexto) {
        Long id = (Long) contexto.getContext().get("incidenciaId");
        return acciones.proponerAsignacion(id, tecnico); // reutiliza tu validación
    }
}