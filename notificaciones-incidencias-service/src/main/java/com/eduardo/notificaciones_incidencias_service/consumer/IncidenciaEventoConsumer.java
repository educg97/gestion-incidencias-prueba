package com.eduardo.notificaciones_incidencias_service.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.eduardo.notificaciones_incidencias_service.model.IncidenciaEvento;
import com.eduardo.notificaciones_incidencias_service.service.NotificacionService;

@Component
public class IncidenciaEventoConsumer {

    private final NotificacionService notificacionService;

    public IncidenciaEventoConsumer(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    @KafkaListener(topics = "incidencias.eventos")
    public void consumir(IncidenciaEvento evento) {
    	notificacionService.notificar(evento);
    }
}
