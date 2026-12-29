package com.eduardo.notificaciones_incidencias_service.config;

import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConsumerConfig {

    @Bean
    DefaultErrorHandler errorHandler(KafkaTemplate<Object, Object> kafka) {
        // a dónde va el mensaje que no se puede procesar
        var recoverer = new DeadLetterPublishingRecoverer(kafka,
            (_, _) -> new TopicPartition("incidencias.eventos.dlq", -1));

        // 2 reintentos, separados 2 segundos
        return new DefaultErrorHandler(recoverer, new FixedBackOff(2000L, 2));
    }
}