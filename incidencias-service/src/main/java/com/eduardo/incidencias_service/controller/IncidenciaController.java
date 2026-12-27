package com.eduardo.incidencias_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.eduardo.incidencias_service.dto.AsignarTecnicoRequest;
import com.eduardo.incidencias_service.dto.IncidenciaResponse;
import com.eduardo.incidencias_service.dto.NuevaIncidencia;
import com.eduardo.incidencias_service.service.IncidenciaService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/incidencias")
public class IncidenciaController {
	private final IncidenciaService service;
	
	public IncidenciaController(IncidenciaService service) {
        this.service = service;
    }
	
	@Operation(summary= "Nueva incidencia", description= "Crea una nueva incidencia")
    @PostMapping(value= "NuevaIncidencia")
    @ResponseStatus(HttpStatus.CREATED)
    public IncidenciaResponse reportarNuevaIncidencia(@Valid @RequestBody NuevaIncidencia datos) {
        return IncidenciaResponse.fromEntity(service.reportarNuevaIncidencia(datos));
    }
	
	@Operation(summary= "Lista de incidencias", description= "Devuelve el listado de todas las incidencias registradas")
	@GetMapping(value= "ObtenerIncidencias")
    public List<IncidenciaResponse> obtenerIncidencias() {
        return service.obtenerIncidencias().stream()
        		.map(IncidenciaResponse::fromEntity)
        		.toList();
    }
	
	@Operation(summary= "Obtener incidencia por id", description= "Devuelve la incidencia encontrada por id")
	@GetMapping(value= "ObtenerIncidencia/{incidenciaId}")
    public IncidenciaResponse obtenerIncidencia(@PathVariable Long incidenciaId) {
        return IncidenciaResponse.fromEntity(service.obtenerIncidencia(incidenciaId));
    }
	
	@Operation(summary= "Asignar técnico a incidencia", description= "Asigna un técnico a una incidencia y cambia el estado de esta a 'EN_CURSO'")
	@PatchMapping(value= "/{incidenciaId}/AsignarTecnico")
    @ResponseStatus(HttpStatus.OK)
    public IncidenciaResponse asignarTecnico(@PathVariable Long incidenciaId, @Valid @RequestBody AsignarTecnicoRequest datos) {
        return IncidenciaResponse.fromEntity(service.asignarTecnico(incidenciaId, datos));
    }
	
	@Operation(summary= "Marcar una incidencia como resuelta", description= "Cambia el estado de esta una incidencia a 'RESUELTA'")
	@PatchMapping(value= "/{incidenciaId}/ResolverIncidencia")
    @ResponseStatus(HttpStatus.OK)
    public IncidenciaResponse resolverIncidencia(@PathVariable Long incidenciaId) {
        return IncidenciaResponse.fromEntity(service.resolverIncidencia(incidenciaId));
    }
}
