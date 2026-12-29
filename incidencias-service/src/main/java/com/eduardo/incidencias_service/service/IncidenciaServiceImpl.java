package com.eduardo.incidencias_service.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eduardo.incidencias_service.dto.AsignarTecnicoRequest;
import com.eduardo.incidencias_service.dto.NuevaIncidencia;
import com.eduardo.incidencias_service.event.IncidenciaEvento;
import com.eduardo.incidencias_service.event.TipoEventoIncidencia;
import com.eduardo.incidencias_service.exception.IncidenciaNoEncontradaException;
import com.eduardo.incidencias_service.model.Incidencia;
import com.eduardo.incidencias_service.model.PrioridadIncidencia;
import com.eduardo.incidencias_service.repository.IncidenciaRepository;
import com.eduardo.incidencias_service.service.plazo_prioridad.PlazoStrategy;

@Service
public class IncidenciaServiceImpl implements IncidenciaService {
	
	private final IncidenciaRepository incidenciasRepo;
	private final Map<PrioridadIncidencia, PlazoStrategy> estrategiasFechaLimite;
	private final ApplicationEventPublisher eventos;
	
    public IncidenciaServiceImpl(IncidenciaRepository incidenciasRepo, List<PlazoStrategy> lista, ApplicationEventPublisher eventos) {
        this.incidenciasRepo = incidenciasRepo;
        this.estrategiasFechaLimite = lista.stream().collect(Collectors.toMap(PlazoStrategy::prioridadIncidencia, strategy -> strategy));
        this.eventos = eventos;
    }

	@Override
	@Transactional
	public Incidencia reportarNuevaIncidencia(NuevaIncidencia datos) {
		LocalDateTime fechaCreacion = LocalDateTime.now();
		LocalDateTime fechaLimite = estrategiasFechaLimite.get(datos.prioridad()).calcularFechaLimite(fechaCreacion);
		Incidencia nuevaIncidencia = incidenciasRepo.save(new Incidencia(datos.titulo(), datos.descripcion(), datos.prioridad(), datos.usuario(), fechaCreacion, fechaLimite));
		
		eventos.publishEvent(IncidenciaEvento.constructorDesdeTipoEIncidencia(TipoEventoIncidencia.INCIDENCIA_ABIERTA, nuevaIncidencia));
		
		return nuevaIncidencia;
	}

	@Override
	public List<Incidencia> obtenerIncidencias() {
		return incidenciasRepo.findAll();
	}

	@Override
	public Incidencia obtenerIncidencia(Long incidenciaId) {
		return incidenciasRepo.findById(incidenciaId).orElseThrow(() -> new IncidenciaNoEncontradaException(incidenciaId));
	}
	
	@Override
	@Transactional
	public Incidencia asignarTecnico(Long incidenciaId, AsignarTecnicoRequest datos) {
        Incidencia incidencia = obtenerIncidencia(incidenciaId);
        incidencia.asignarTecnico(datos.tecnico());
        
        eventos.publishEvent(IncidenciaEvento.constructorDesdeTipoEIncidencia(TipoEventoIncidencia.TECNICO_ASIGNADO, incidencia));
        return incidencia;
    }

	@Override
	@Transactional
	public Incidencia resolverIncidencia(Long incidenciaId) {
        Incidencia incidencia = obtenerIncidencia(incidenciaId);
        incidencia.resolverIncidencia(LocalDateTime.now());
        
        eventos.publishEvent(IncidenciaEvento.constructorDesdeTipoEIncidencia(TipoEventoIncidencia.INCIDENCIA_RESUELTA, incidencia));
        return incidencia;
    }

}
