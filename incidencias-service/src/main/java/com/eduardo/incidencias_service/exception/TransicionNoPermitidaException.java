package com.eduardo.incidencias_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.eduardo.incidencias_service.model.EstadoIncidencia;

@SuppressWarnings("serial")
@ResponseStatus(HttpStatus.CONFLICT)
public class TransicionNoPermitidaException extends RuntimeException {
    public TransicionNoPermitidaException(EstadoIncidencia actual, EstadoIncidencia nuevo) {
        super("No se puede pasar de " + actual + " a " + nuevo);
    }
}