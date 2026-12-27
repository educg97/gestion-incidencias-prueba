package com.eduardo.incidencias_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AsignarTecnicoRequest(
    @Schema(description = "Nombre del técnico que se va a asignar a la incidencia")
    @NotBlank
    @Size(max = 255)
    String tecnico
) {}
