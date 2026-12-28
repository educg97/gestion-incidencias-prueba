package com.eduardo.incidencias_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.eduardo.incidencias_service.model.PrioridadIncidencia;
import com.eduardo.incidencias_service.service.plazo_prioridad.PlazoAltaStrategy;
import com.eduardo.incidencias_service.service.plazo_prioridad.PlazoBajaStrategy;
import com.eduardo.incidencias_service.service.plazo_prioridad.PlazoMediaStrategy;

class PlazoStrategyTest {

    private PlazoAltaStrategy estrategiaAlta = new PlazoAltaStrategy();
    private PlazoMediaStrategy estrategiaMedia = new PlazoMediaStrategy();
    private PlazoBajaStrategy estrategiaBaja = new PlazoBajaStrategy();

    @Test
    void prioridadAltaTest() {
        LocalDateTime fechaCreacion = LocalDateTime.of(2026, 12, 28, 10, 0);

        LocalDateTime fechaLimite = estrategiaAlta.calcularFechaLimite(fechaCreacion);

        assertEquals(LocalDateTime.of(2026, 12, 28, 14, 0), fechaLimite);
        assertEquals(PrioridadIncidencia.ALTA, estrategiaAlta.prioridadIncidencia());
    }

    @Test
    void prioridadMediaTest() {
        LocalDateTime fechaCreacion = LocalDateTime.of(2026, 12, 28, 10, 0);

        LocalDateTime fechaLimite = estrategiaMedia.calcularFechaLimite(fechaCreacion);

        assertEquals(LocalDateTime.of(2026, 12, 29, 10, 0), fechaLimite);
        assertEquals(PrioridadIncidencia.MEDIA, estrategiaMedia.prioridadIncidencia());
    }

    @Test
    void prioridadBajaTest() {
        LocalDateTime fechaCreacion = LocalDateTime.of(2026, 12, 28, 10, 0);

        LocalDateTime fechaLimite = estrategiaBaja.calcularFechaLimite(fechaCreacion);

        assertEquals(LocalDateTime.of(2026, 12, 31, 10, 0), fechaLimite);
        assertEquals(PrioridadIncidencia.BAJA, estrategiaBaja.prioridadIncidencia());
    }
}