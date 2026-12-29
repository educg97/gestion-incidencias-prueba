package com.eduardo.incidencias_service.agente;

import java.util.Map;
import java.util.UUID;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/agente")
public class AgenteController {
    private final ChatClient chat;
    private final AccionesPendientes pendientes;

    public AgenteController(ChatClient.Builder builder, IncidenciaTools tools, AccionesTools accionesTools, AccionesPendientes pendientes) {
        this.pendientes = pendientes;
        this.chat = builder
                .defaultSystem("""
                    Eres un asistente de gestión de incidencias. Responde en español.
					Usa las herramientas para obtener datos y no inventes nada.
					Cuando el usuario pida resolver o asignar, llama directamente a la herramienta
					de propuesta. No pidas permiso: la confirmación la gestiona la aplicación.
					Después, indica que queda pendiente y da el id de la propuesta.
					Si no puedes hacer algo, dilo.
                    """)
                .defaultTools(tools, accionesTools)
                .build();
    }

    @PostMapping
    public String preguntar(@RequestBody String pregunta) {
        return chat.prompt().user(pregunta).call().content();
    }

    @GetMapping("/acciones")
    public Map<UUID, String> acciones() {
        return pendientes.listar();
    }

    @PostMapping("/acciones/{id}/confirmar")
    public String confirmar(@PathVariable UUID id) {
        return pendientes.confirmar(id);
    }
}