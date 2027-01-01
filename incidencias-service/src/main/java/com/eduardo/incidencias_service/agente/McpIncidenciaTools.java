package com.eduardo.incidencias_service.agente;

import java.util.List;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import com.eduardo.incidencias_service.dto.IncidenciaResponse;

//Escaparate MCP: decide QUÉ se ofrece a clientes externos.
//La lógica sigue en las clases que ya tenías
@Component
public class McpIncidenciaTools {

 private final IncidenciaTools consultas;
 private final SimilaresTools similares;

 public McpIncidenciaTools(IncidenciaTools consultas, SimilaresTools similares) {
     this.consultas = consultas;
     this.similares = similares;
 }

 @McpTool(description = "Lista todas las incidencias con estado, prioridad y técnico")
 public List<IncidenciaResponse> listarIncidencias() {
     return consultas.listarIncidencias();
 }

 @McpTool(description = "Devuelve el detalle de una incidencia por su id")
 public IncidenciaResponse consultarIncidencia(
         @McpToolParam(description = "Id numérico de la incidencia") Long id) {
     return consultas.consultarIncidencia(id);
 }

 @McpTool(description = "Busca incidencias ya resueltas parecidas a un problema")
 public List<String> buscarSimilares(
         @McpToolParam(description = "Descripción del problema") String problema) {
     return similares.buscarSimilares(problema);
 }
}