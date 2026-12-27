package com.eduardo.incidencias_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@SuppressWarnings("serial")
@ResponseStatus(HttpStatus.NOT_FOUND)
public class IncidenciaNoEncontradaException extends RuntimeException {
    public IncidenciaNoEncontradaException(Long id) {
        super("Incidencia no encontrada: " + id);
    }
}