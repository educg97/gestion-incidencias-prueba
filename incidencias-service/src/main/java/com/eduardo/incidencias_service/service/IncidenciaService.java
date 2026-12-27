package com.eduardo.incidencias_service.service;

import java.util.List;

import com.eduardo.incidencias_service.dto.AsignarTecnicoRequest;
import com.eduardo.incidencias_service.dto.NuevaIncidencia;
import com.eduardo.incidencias_service.model.Incidencia;

public interface IncidenciaService {
	Incidencia reportarNuevaIncidencia(NuevaIncidencia incidencia);
	
	List<Incidencia> obtenerIncidencias(); 
	
	Incidencia obtenerIncidencia(Long incidenciaId);
	
	Incidencia asignarTecnico(Long incidenciaId, AsignarTecnicoRequest datos);
	
	Incidencia resolverIncidencia(Long incidenciaId);
}
