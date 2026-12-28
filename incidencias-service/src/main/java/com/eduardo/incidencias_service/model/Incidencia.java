package com.eduardo.incidencias_service.model;


import java.time.LocalDateTime;

import com.eduardo.incidencias_service.exception.TransicionNoPermitidaException;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Incidencia {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
	private String titulo;
	private String descripcion;
	@Enumerated(EnumType.STRING)
    private PrioridadIncidencia prioridad;
	@Enumerated(EnumType.STRING)
    private EstadoIncidencia estado;
	private String usuario;
	private String tecnico;
	private LocalDateTime fechaCreacion;
	private LocalDateTime fechaResolucion;
	private LocalDateTime fechaLimite;
	
	public Incidencia(String titulo, String descripcion, PrioridadIncidencia prioridad, String usuario, LocalDateTime fechaCreacion, LocalDateTime fechaLimite) {
		this.titulo = titulo;
		this.descripcion = descripcion;
		this.prioridad = prioridad;
		this.usuario = usuario;
		this.estado = EstadoIncidencia.ABIERTA;
		this.fechaCreacion = fechaCreacion;
		this.fechaLimite = fechaLimite;
	}
	
	public void asignarTecnico(String tecnico) {
        cambiarEstado(EstadoIncidencia.ABIERTA, EstadoIncidencia.EN_CURSO);
        this.tecnico = tecnico;
    }

    public void resolverIncidencia(LocalDateTime fecha) {
        cambiarEstado(EstadoIncidencia.EN_CURSO, EstadoIncidencia.RESUELTA);
        this.fechaResolucion = fecha;
    }

    private void cambiarEstado(EstadoIncidencia esperado, EstadoIncidencia nuevo) {
        if (this.estado != esperado) {
            throw new TransicionNoPermitidaException(estado, nuevo);
        }
        this.estado = nuevo;
    }
}
