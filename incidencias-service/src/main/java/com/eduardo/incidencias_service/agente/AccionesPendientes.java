package com.eduardo.incidencias_service.agente;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AccionesPendientes {
    public record Accion(String descripcion, Runnable ejecutar) {}
    private final Map<UUID, Accion> pendientes = new ConcurrentHashMap<>();

    public String registrar(String descripcion, Runnable ejecutar) {
        UUID id = UUID.randomUUID();
        pendientes.put(id, new Accion(descripcion, ejecutar));
        return "PENDIENTE de confirmación (no ejecutado). Id: " + id;
    }

    public Map<UUID, String> listar() {
        return pendientes.entrySet().stream().collect(
            Collectors.toMap(Map.Entry::getKey, e -> e.getValue().descripcion()));
    }

    public String confirmar(UUID id) {
        Accion accion = pendientes.remove(id);
        if (accion == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        accion.ejecutar().run();
        return "Ejecutado: " + accion.descripcion();
    }
}