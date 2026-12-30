package com.eduardo.incidencias_service.agente;


import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class TecnicoTools {
	public record Tecnico(String nombre, String especialidad) {}

    private static final List<Tecnico> TECNICOS = List.of(
            new Tecnico("Laura", "redes"),
            new Tecnico("Marcos", "bases de datos"),
            new Tecnico("Ana", "aplicaciones web"));

    @Tool(description = "Lista los técnicos disponibles y su especialidad")
    public List<Tecnico> listarTecnicos() {
        return TECNICOS;
    }

    public boolean existe(String nombre) {
        return TECNICOS.stream().anyMatch(tecnico -> tecnico.nombre().equalsIgnoreCase(nombre));
    }
}