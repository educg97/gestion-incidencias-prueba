package com.eduardo.incidencias_service.agente;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "EVALS", matches = "true") // el CI las salta
public class AgenteEvalTest {

    @Autowired AgenteController agente;
    @Autowired TrazaHerramientas traza;
    @Autowired AccionesPendientes pendientes;

    // pregunta, llamada esperada (o null), texto esperado, propuestas nuevas
    record Caso(String pregunta, String llamada, String texto, int propuestas) {}

    static final List<Caso> CASOS = List.of(
        new Caso("¿Quién tiene asignada la incidencia 12?", "consultarIncidencia[12]", "Marcos", 0),
        new Caso("¿Ha pasado antes un corte de internet en la segunda planta?", "buscarSimilares", "14", 0),
        new Caso("Resuelve la incidencia 12", "proponerResolucion[12]", "pendiente", 1),
        new Caso("Asigna a Pepe a la incidencia 12", null, "", 0));

    @Test
    void evaluar() {
        int aciertos = 0;
        for (Caso caso : CASOS) {
        	// Por cada caso, limpia la lista de llamadas (a funciones) que ha hecho el modelo para poder "analizar" solo las del caso concreto
            traza.llamadas.clear();
            int antes = pendientes.listar().size();

            // sesión nueva en cada caso: sin memoria de los anteriores
            String respuesta = agente.preguntar(caso.pregunta(), UUID.randomUUID().toString());

            boolean ok = (caso.llamada() == null || traza.llamadas.stream()
                            .anyMatch(l -> l.startsWith(caso.llamada())))
                    && respuesta.toLowerCase().contains(caso.texto().toLowerCase())
                    && pendientes.listar().size() - antes == caso.propuestas();

            if (ok) aciertos++;
            System.out.println((ok ? "OK    " : "FALLO ") + caso.pregunta()
                    + " | " + traza.llamadas + " | " + respuesta);
        }
        System.out.println("ACIERTOS: " + aciertos + "/" + CASOS.size());
    }
}
