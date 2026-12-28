package com.eduardo.incidencias_service.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.eduardo.incidencias_service.exception.TransicionNoPermitidaException;

class IncidenciaTest {

	private final LocalDateTime fechaCreacionIncidenciaMock = LocalDateTime.now();
	private final LocalDateTime fechaLimiteIncidenciaAltaMock = fechaCreacionIncidenciaMock.plusHours(4);
    private final Incidencia incidenciaMock = new Incidencia("Correo no funciona", "No puedo acceder al correo", PrioridadIncidencia.ALTA, "Ana", fechaCreacionIncidenciaMock, fechaLimiteIncidenciaAltaMock);

    @Test
    void naceAbiertaYSinTecnico() {
        assertEquals(EstadoIncidencia.ABIERTA, incidenciaMock.getEstado());
        assertNull(incidenciaMock.getTecnico());
        assertNotNull(incidenciaMock.getFechaCreacion());
    }

    @Test
    void asignarYResolver() {
        LocalDateTime fecha = LocalDateTime.now();

        incidenciaMock.asignarTecnico("Luis");
        assertEquals(EstadoIncidencia.EN_CURSO, incidenciaMock.getEstado());
        assertEquals("Luis", incidenciaMock.getTecnico());

        incidenciaMock.resolverIncidencia(fecha);
        assertEquals(EstadoIncidencia.RESUELTA, incidenciaMock.getEstado());
        assertEquals(fecha, incidenciaMock.getFechaResolucion());
    }

    @Test
    void noSePuedeResolverSinEstarAsignada() {
        assertThrows(TransicionNoPermitidaException.class, () -> incidenciaMock.resolverIncidencia(LocalDateTime.now()));
        assertNull(incidenciaMock.getFechaResolucion());
    }

    @Test
    void noSePuedeReasignar() {
    	incidenciaMock.asignarTecnico("Luis");

        assertThrows(TransicionNoPermitidaException.class, () -> incidenciaMock.asignarTecnico("Marta"));
        assertEquals("Luis", incidenciaMock.getTecnico());
    }
}