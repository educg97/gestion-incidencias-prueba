package com.eduardo.notificaciones_incidencias_service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.eduardo.notificaciones_incidencias_service.model.IncidenciaEvento;

@Service
public class NotificacionServiceImpl implements NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionServiceImpl.class);

    @Override
    public void notificar(IncidenciaEvento evento) {
        if (evento.titulo().contains("FALLAR")) {
            throw new IllegalStateException("Fallo forzado para probar la DLQ");
        }

        String mensaje = switch (evento.tipoEvento()) {
            case "INCIDENCIA_ABIERTA" -> "se ha abierto";
            case "TECNICO_ASIGNADO" -> "se ha asignado a " + evento.tecnico();
            case "INCIDENCIA_RESUELTA" -> "se ha resuelto";
            default -> throw new IllegalArgumentException(
                    "Tipo de evento desconocido: " + evento.tipoEvento());
        };

        log.info("Email a {}: tu incidencia {} {}",
                evento.usuario(), evento.incidenciaId(), mensaje);
    }
}