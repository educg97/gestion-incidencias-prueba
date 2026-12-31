package com.eduardo.incidencias_service.agente;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/agente")
public class AgenteController {
    private final ChatClient chat;
    private final AccionesPendientes pendientes;
    private final SimilaresTools similaresTools;

    public AgenteController(ChatClient.Builder builder, IncidenciaTools tools, AccionesTools accionesTools, AccionesPendientes pendientes, TecnicoTools tecnicoTools, SessionService sessionService, SimilaresTools similaresTools) {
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
                .defaultTools(tools, accionesTools, tecnicoTools, similaresTools)
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .build();
        
        this.similaresTools = similaresTools;
    }

    @PostMapping
    public String preguntar(@RequestBody String pregunta, @RequestHeader(value = "X-Session" /*, defaultValue = "demo" */) String sesion) {
    	return chat.prompt()
                .user(pregunta)
                .advisors(SessionAdvisors.session(sesion))
                .call()
                .content();
    }

    @GetMapping("/acciones")
    public Map<UUID, String> acciones() {
        return pendientes.listar();
    }

    @PostMapping("/acciones/{id}/confirmar")
    public String confirmar(@PathVariable UUID id) {
        return pendientes.confirmar(id);
    }
    
    @GetMapping("/similares")
    public List<String> similares(@RequestParam String problema) {
        return similaresTools.buscarSimilares(problema);
    }
}