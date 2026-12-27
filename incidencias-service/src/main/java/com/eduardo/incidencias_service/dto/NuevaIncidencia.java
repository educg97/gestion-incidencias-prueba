package com.eduardo.incidencias_service.dto;

import com.eduardo.incidencias_service.model.PrioridadIncidencia;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NuevaIncidencia(

    @Schema(description = "Título de la incidencia")
    @NotBlank
    @Size(max = 255)
    String titulo,

    @Schema(description = "Descripción de la incidencia")
    @NotBlank
    @Size(max = 255)
    String descripcion,

    @Schema(description = "Prioridad de la incidencia")
    @NotNull
    PrioridadIncidencia prioridad,

    @Schema(description = "Usuario que crea la incidencia")
    @NotBlank
    @Size(max = 255)
    String usuario

) {}