package com.eduardo.incidencias_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import com.eduardo.incidencias_service.dto.AsignarTecnicoRequest;
import com.eduardo.incidencias_service.dto.NuevaIncidencia;
import com.eduardo.incidencias_service.exception.IncidenciaNoEncontradaException;
import com.eduardo.incidencias_service.exception.TransicionNoPermitidaException;
import com.eduardo.incidencias_service.model.EstadoIncidencia;
import com.eduardo.incidencias_service.model.Incidencia;
import com.eduardo.incidencias_service.model.PrioridadIncidencia;
import com.eduardo.incidencias_service.repository.IncidenciaRepository;
import com.eduardo.incidencias_service.service.plazo_prioridad.PlazoAltaStrategy;
import com.eduardo.incidencias_service.service.plazo_prioridad.PlazoBajaStrategy;
import com.eduardo.incidencias_service.service.plazo_prioridad.PlazoMediaStrategy;

@ExtendWith(MockitoExtension.class)
public class IncidenciaServiceImplTest {
	@Mock IncidenciaRepository incidenciasRepo;
	// @InjectMocks IncidenciaServiceImpl incidenciaService;
	IncidenciaServiceImpl incidenciaService;
	@Mock ApplicationEventPublisher eventos;
	
	NuevaIncidencia nuevaIncidencia = new NuevaIncidencia("Incidencia de tests", "Esta es una incidencia de pruebas", PrioridadIncidencia.BAJA, "Edu");
	
	private final LocalDateTime fechaCreacionIncidenciaMock = LocalDateTime.now();
	private final LocalDateTime fechaLimiteIncidenciaAltaMock = fechaCreacionIncidenciaMock.plusHours(4);
	// private final LocalDateTime fechaLimiteIncidenciaMediaMock = fechaCreacionIncidenciaMock.plusHours(24);
	// private final LocalDateTime fechaLimiteIncidenciaBajaMock = fechaCreacionIncidenciaMock.plusHours(72);
	private final Incidencia incidenciaMock = new Incidencia("Correo no funciona", "No puedo acceder al correo", PrioridadIncidencia.ALTA, "Ana", fechaCreacionIncidenciaMock, fechaLimiteIncidenciaAltaMock);
	
	AsignarTecnicoRequest asignarTecnicoBody = new AsignarTecnicoRequest("Técnico de pruebas");
	
	@BeforeEach
    void preparar() {
		incidenciaService = new IncidenciaServiceImpl(incidenciasRepo, List.of(new PlazoAltaStrategy(), new PlazoMediaStrategy(), new PlazoBajaStrategy()), eventos);
    }
	
	
	@Test
	void enviarNuevaIncidencia() {
		/// Simulate database interactions using Mockito:
        // When save() is called with any Incidencia object, return that same object.
        // Since incidenciasRepo is a mock repository, we must define what save() should return.
        when(incidenciasRepo.save(any(Incidencia.class))).thenAnswer(i -> i.getArgument(0));
        
        // Execute the reservation process
        Incidencia incidenciaCreada = incidenciaService.reportarNuevaIncidencia(nuevaIncidencia);
        
        // Check that new incidencia status = ABIERTA
        assertEquals(EstadoIncidencia.ABIERTA, incidenciaCreada.getEstado());
        // Check that new incidencia does not have tecnico
        assertNull(incidenciaCreada.getTecnico());
     // Check that new incidencia fecha limite = fecha creación + 72H (prioridad BAJA strategy)
        assertEquals(incidenciaCreada.getFechaCreacion().plusHours(72), incidenciaCreada.getFechaLimite());
        // Verify that reportarNuevaIncidencia() called the repository's save() method with a Reserva object
        verify(incidenciasRepo).save(any(Incidencia.class));
	}
	
	@Test
	void incidenciaNoEncontrada() {
		/* Simulate database interactions using Mockito */
    	// Set to return empty when findById is called
		when(incidenciasRepo.findById(any(Long.class))).thenReturn(Optional.empty());
		
		// Check that a IncidenciaNoEncontradaException is thrown when service.obtenerIncidencia(1L) is executed as findById was set to return empty
        assertThrows(IncidenciaNoEncontradaException.class, () -> incidenciaService.obtenerIncidencia(1L));
	}
	
	
	// ASSIGN TECHNICIAN TESTS:
	@Test
	void asignarTecnicoCorrectamente() {
		/* Simulate database interactions using Mockito */
    	// Set to return incidenciaMock when findById is called
		when(incidenciasRepo.findById(any(Long.class))).thenReturn(Optional.of(incidenciaMock));
		
		// Execute asignarTecnico to Incidencia with ID: 1
		Incidencia response = incidenciaService.asignarTecnico(1L, asignarTecnicoBody);
		
		assertNotNull(response, "El resultado no debería ser nulo");
		// Check that the tecnico has been assigned to the incidencia
		assertEquals("Técnico de pruebas", response.getTecnico());
		// Check that the incidencia status has chanched to EN_CURSO
		assertEquals(EstadoIncidencia.EN_CURSO, response.getEstado());
	}
	
	@Test
	void asignarTecnicoIncidenciaNoAbierta() {
		incidenciaMock.asignarTecnico(asignarTecnicoBody.tecnico());
		AsignarTecnicoRequest otroTecnico = new AsignarTecnicoRequest("Luis");
		
		/* Simulate database interactions using Mockito */
    	// Set to return incidencia that has already "EN_CURSO" status when findById is called
		when(incidenciasRepo.findById(any(Long.class))).thenReturn(Optional.of(incidenciaMock));
		
		// Check that a TransicionNoPermitidaException is thrown when incidenciaService.asignarTecnico is executed
        assertThrows(TransicionNoPermitidaException.class, () -> incidenciaService.asignarTecnico(1L, otroTecnico));
	}
	
	@Test
	void asignarTecnicoIncidenciaNoEncontrada() {
		/* Simulate database interactions using Mockito */
		// Set to return empty when findById is called
		when(incidenciasRepo.findById(any(Long.class))).thenReturn(Optional.empty());
		
		// Check that a IncidenciaNoEncontradaException is thrown when incidenciaService.asignarTecnico is executed
        assertThrows(IncidenciaNoEncontradaException.class, () -> incidenciaService.asignarTecnico(1L, asignarTecnicoBody));
	}
	
	
	// CLOSE INCIDENCE TESTS:
	@Test
	void resolverIncidenciaCorrectamente() {
		incidenciaMock.asignarTecnico(asignarTecnicoBody.tecnico());
		
		/* Simulate database interactions using Mockito */
    	// Set to return incidenciaMock when findById is called
		when(incidenciasRepo.findById(any(Long.class))).thenReturn(Optional.of(incidenciaMock));
		
		// Execute asignarTecnico to Incidencia with ID: 1
		Incidencia response = incidenciaService.resolverIncidencia(1L);
		
		assertNotNull(response);
		// Check that the incidencia status has chanched to EN_CURSO
		assertEquals(EstadoIncidencia.RESUELTA, response.getEstado());
		// Check that fecha resolución is not null anymore
		assertNotNull(response.getFechaResolucion());
	}
	
	@Test
	void resolverIncidenciaNoEnCurso() {
		/* Simulate database interactions using Mockito */
    	// Set to return incidencia that does not have "EN_CURSO" status when findById is called
		when(incidenciasRepo.findById(any(Long.class))).thenReturn(Optional.of(incidenciaMock));
		
		// Check that a TransicionNoPermitidaException is thrown when incidenciaService.resolverIncidencia is executed
        assertThrows(TransicionNoPermitidaException.class, () -> incidenciaService.resolverIncidencia(1L));
	}
	
	@Test
	void resolverIncidenciaNoEncontrada() {
		/* Simulate database interactions using Mockito */
		// Set to return empty when findById is called
		when(incidenciasRepo.findById(any(Long.class))).thenReturn(Optional.empty());
		
		// Check that a IncidenciaNoEncontradaException is thrown when incidenciaService.resolverIncidencia is executed
        assertThrows(IncidenciaNoEncontradaException.class, () -> incidenciaService.resolverIncidencia(1L));
	}
}
