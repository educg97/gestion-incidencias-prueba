package com.eduardo.incidencias_service.agente;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Aspect      // añade comportamiento a otros métodos
@Component
public class TrazaHerramientas {
    
	// herramientas llamadas, para que las evals puedan comprobarlas
    public final List<String> llamadas = new CopyOnWriteArrayList<>();

    // Se ejecuta "alrededor" de cualquier método con @Tool o @McpTool
    @Around("@annotation(org.springframework.ai.tool.annotation.Tool) || "
          + "@annotation(org.springframework.ai.mcp.annotation.McpTool)")
    public Object trazar(ProceedingJoinPoint llamada) throws Throwable {
        String nombre = llamada.getSignature().toShortString();
        String argumentos = Arrays.toString(llamada.getArgs()); // lo que envió el modelo
        long inicio = System.nanoTime();
        
        llamadas.add(llamada.getSignature().getName() + argumentos);
        
        try {
            Object resultado = llamada.proceed(); // aquí se ejecuta tu método (el método al que llama el agente) 
            log.info("HERRAMIENTA {} args={} OK {} ms", nombre, argumentos,
                    (System.nanoTime() - inicio) / 1_000_000);
            return resultado;
        } catch (Throwable e) {
            log.warn("HERRAMIENTA {} args={} ERROR {}", nombre, argumentos, e.getMessage());
            throw e; // no ocultamos el fallo
        }
    }
}