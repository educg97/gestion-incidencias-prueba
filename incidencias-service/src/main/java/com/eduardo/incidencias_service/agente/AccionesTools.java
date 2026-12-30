package com.eduardo.incidencias_service.agente;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import com.eduardo.incidencias_service.dto.AsignarTecnicoRequest;
import com.eduardo.incidencias_service.service.IncidenciaService;

@Component
public class AccionesTools {
    private final IncidenciaService service;
    private final AccionesPendientes pendientes;
    private final TecnicoTools tecnicos;

    public AccionesTools(IncidenciaService service, AccionesPendientes pendientes, TecnicoTools tecnicos) {
        this.service = service;
        this.pendientes = pendientes;
        this.tecnicos = tecnicos;
    }

    @Tool(description = """
            Registra una solicitud para resolver una incidencia. NO la resuelve:
            queda pendiente hasta que el usuario la confirme. Llámala directamente
            cuando el usuario pida resolver, sin preguntar antes
            """)
    public String proponerResolucion(Long id) {
        System.out.println("TOOL proponerResolucion " + id);
        return pendientes.registrar("Resolver incidencia " + id,
                () -> service.resolverIncidencia(id));
    }

    @Tool(description = "Propone asignar un técnico a una incidencia. Requiere confirmación humana")
    public String proponerAsignacion(Long id, String tecnico) {
        System.out.println("TOOL proponerAsignacion " + id + " " + tecnico);
        if (tecnico == null || tecnico.isBlank()) return "Falta el nombre del técnico";
        if (!tecnicos.existe(tecnico)) return "Ese técnico no existe. Usa listarTecnicos";
        return pendientes.registrar("Asignar " + tecnico + " a la incidencia " + id,
                () -> service.asignarTecnico(id, new AsignarTecnicoRequest(tecnico)));
    }
}
