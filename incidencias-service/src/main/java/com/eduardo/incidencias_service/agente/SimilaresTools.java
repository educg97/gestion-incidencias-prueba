package com.eduardo.incidencias_service.agente;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.ai.document.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import com.eduardo.incidencias_service.model.EstadoIncidencia;
import com.eduardo.incidencias_service.service.IncidenciaService;

/*
 * BÚSQUEDA DE INCIDENCIAS PARECIDAS (RAG)
 *
 *   INDEXAR:  incidencia resuelta → texto → [bge-m3] → vector → store (memoria)
 *   BUSCAR:   problema → normalizar → [bge-m3] → vector → comparar
 *             → descartar lo que no llegue al umbral → máximo 3
 *   RESPONDER: resultado en texto → [qwen] → respuesta para el usuario
 */
@Component
public class SimilaresTools {

    // Similitud mínima para considerar parecida una incidencia.
    // Provisional: sale de muy pocas pruebas, hay que revisarlo con más datos
    private static final double UMBRAL = 0.60;

    // De aquí salen las incidencias (PostgreSQL)
    private final IncidenciaService service;

    // Almacén en MEMORIA: guarda texto + vector + metadatos
    private final VectorStore store;

    // Ids ya guardados en el almacén, para no repetirlos
    private final Set<Long> indexadas = new HashSet<>();
    
    public SimilaresTools(IncidenciaService service, VectorStore store) {
        this.service = service;
        this.store = store;
    }

    // qwen NO ve este código: solo el nombre, la descripción y el parámetro
    @Tool(description = "Busca incidencias ya resueltas parecidas a un problema descrito")
    public synchronized List<String> buscarSimilares(String problema) {
        // "problema" lo rellena qwen a partir de tu pregunta
        System.out.println("TOOL buscarSimilares " + problema);

        // ───────────── 1. INDEXAR lo que falte ─────────────
        for (var i : service.obtenerIncidencias()) {

            boolean resuelta = i.getEstado() == EstadoIncidencia.RESUELTA;

            // add() apunta el id y devuelve true solo si es nuevo
            if (resuelta && indexadas.add(i.getId())) {
            	
            	var documento = new Document(
            	        // mismo id de incidencia → mismo UUID → se sobrescribe, no se duplica
            	        UUID.nameUUIDFromBytes(("incidencia-" + i.getId()).getBytes()).toString(),
            	        // TEXTO → se convierte en vector
            	        i.getTitulo() + ". " + i.getDescripcion(),
            	        // ETIQUETAS → se guardan al lado, sin vectorizar
            	        Map.of("id", i.getId(), "tecnico", String.valueOf(i.getTecnico())));

                // AQUÍ se llama a bge-m3 y se guarda el vector
                store.add(List.of(documento));
            }
        }

        // ───────────── 2. NORMALIZAR la consulta ─────────────
        // (?i) ignora mayúsculas; \\b exige que sea una palabra completa
        String consulta = problema.replaceAll("(?i)\\b(bbdd|bd)\\b", "base de datos");

        // ───────────── 3. BUSCAR ─────────────
        var peticion = SearchRequest.builder()
                .query(consulta)              // texto ya normalizado
                .topK(3)                      // como máximo, 3 resultados
                .similarityThreshold(UMBRAL)  // y solo si llegan al mínimo
                .build();

        // AQUÍ se vectoriza "consulta" y se compara con lo guardado
        var parecidas = store.similaritySearch(peticion);

        // ───────────── 4. DEVOLVER texto a qwen ─────────────
        // Sin resultados: se lo decimos claramente para que no invente
        if (parecidas.isEmpty()) {
            return List.of("No hay incidencias resueltas parecidas.");
        }

        return parecidas.stream()
                .map(d -> "Incidencia " + d.getMetadata().get("id")
                        + ", resuelta por " + d.getMetadata().get("tecnico")
                        + ", similitud " + d.getScore()  // más alta = más parecida
                        + ": " + d.getText())
                .toList();                               // qwen lee esta lista
    }
}