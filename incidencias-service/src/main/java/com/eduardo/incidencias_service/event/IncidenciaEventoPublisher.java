package com.eduardo.incidencias_service.event;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class IncidenciaEventoPublisher {

    private final KafkaTemplate<String, IncidenciaEvento> kafka;

    public IncidenciaEventoPublisher(KafkaTemplate<String, IncidenciaEvento> kafka) {
        this.kafka = kafka;
    }

    @TransactionalEventListener
    public void publicar(IncidenciaEvento evento) {
        kafka.send("incidencias.eventos", String.valueOf(evento.incidenciaId()), evento).whenComplete((_, error) -> {
            if (error != null) {
                System.err.println(
                    "Aviso de " + evento.tipoEvento() + " NO enviado para la incidencia con ID " + evento.incidenciaId()
                    + ": " + error.getMessage()
                );
            }
        });
    }
}