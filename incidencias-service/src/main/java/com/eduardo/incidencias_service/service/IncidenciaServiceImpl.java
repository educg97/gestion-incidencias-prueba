package com.eduardo.incidencias_service.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eduardo.incidencias_service.dto.AsignarTecnicoRequest;
import com.eduardo.incidencias_service.dto.NuevaIncidencia;
import com.eduardo.incidencias_service.exception.IncidenciaNoEncontradaException;
import com.eduardo.incidencias_service.model.Incidencia;
import com.eduardo.incidencias_service.repository.IncidenciaRepository;

@Service
public class IncidenciaServiceImpl implements IncidenciaService {
	
	private final IncidenciaRepository incidenciasRepo;
	
    public IncidenciaServiceImpl(IncidenciaRepository incidenciasRepo) {
        this.incidenciasRepo = incidenciasRepo;
    }

	@Override
	@Transactional
	public Incidencia reportarNuevaIncidencia(NuevaIncidencia datos) {
		return incidenciasRepo.save(new Incidencia(datos.titulo(), datos.descripcion(), datos.prioridad(), datos.usuario()));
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
        return incidencia;
    }

	@Override
	@Transactional
	public Incidencia resolverIncidencia(Long incidenciaId) {
        Incidencia incidencia = obtenerIncidencia(incidenciaId);
        incidencia.resolverIncidencia(LocalDateTime.now());
        return incidencia;
    }

}
