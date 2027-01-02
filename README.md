# Gestión de incidencias con agente de IA

Proyecto de práctica: dos microservicios en Java 25 y Spring Boot 4 para crear, asignar y resolver incidencias, con un agente de IA construido con Spring AI que se ejecuta en local.

## Qué incluye

- **API REST** para el ciclo de vida de una incidencia, con plazos según la prioridad.
- **Eventos en Kafka**, consumidos por un servicio de notificaciones.
- **Agente** que consulta incidencias, recomienda técnicos y propone cambios que requieren confirmación humana.
- **Memoria de sesión** en PostgreSQL.
- **Búsqueda de incidencias parecidas (RAG)** con Qdrant.
- **Servidor MCP** con herramientas de solo lectura.
- **Trazas, límites y evals** básicas del agente.

## Arquitectura

```mermaid
flowchart LR
    U[Usuario] -->|REST| API[incidencias-service]
    U -->|/api/v1/agente| AG[Agente Spring AI]
    C[Cliente MCP] -->|/mcp| MCP[Servidor MCP]
    AG --> H[Herramientas]
    MCP --> H
    H --> API
    AG <--> O[Ollama]
    H --> Q[(Qdrant)]
    API --> DB[(PostgreSQL)]
    API -->|eventos| K[Kafka]
    K --> N[notificaciones-incidencias-service]
```

El agente, el servidor MCP y las herramientas forman parte de `incidencias-service`.

## Tecnologías

Java 25, Spring Boot 4, Spring AI 2.1, PostgreSQL 17, Apache Kafka, Qdrant, Docker Compose y Ollama (`qwen3.5:4b` para conversar y `bge-m3` para *embeddings*).

## Cómo arrancarlo

Requisitos: JDK 25, Docker y Ollama.

```bash
ollama pull qwen3.5:4b
ollama pull bge-m3
docker compose up -d db kafka qdrant
cd incidencias-service
./mvnw spring-boot:run        # en Windows: mvnw.cmd spring-boot:run
```

Para levantar todo en Docker (con Ollama en el equipo anfitrión): `docker compose up -d --build`.

- Swagger: `http://localhost:8080/swagger-ui.html`
- MCP (Streamable HTTP): `http://localhost:8080/mcp`
- Panel de Qdrant: `http://localhost:6333/dashboard`

## Uso del agente

| Método y ruta (`/api/v1/agente`) | Para qué |
|---|---|
| `POST /` | Preguntar. Texto en el cuerpo y cabecera `X-Session` |
| `GET /acciones` | Ver las propuestas pendientes |
| `POST /acciones/{id}/confirmar` | Ejecutar una propuesta (`id` de la acción, no de la incidencia) |
| `GET /similares?problema=...` | Probar la búsqueda sin el modelo de chat |

Ejemplos de preguntas:

- «¿Quién tiene asignada la incidencia 12?»
- «¿Ha pasado antes un corte de internet en la segunda planta?»
- «Resuelve la incidencia 12» (queda pendiente de confirmación)

## Decisiones de diseño

- **El modelo propone y el código decide.** No hay ninguna herramienta que confirme acciones.
- **Las reglas están en el código:** las transiciones de estado y los técnicos válidos no dependen del *prompt*.
- **Por MCP solo se consulta.**
- **La recuperación se prueba por separado.** Una respuesta correcta puede esconder una búsqueda mala: «BBDD» puntuaba muy bajo hasta normalizarlo a «base de datos».

## Evals

Comprueban la herramienta utilizada, el contenido de la respuesta y las propuestas creadas. Necesitan los servicios y Ollama en marcha, y dependen de los datos de prueba cargados en la base de datos.

```bash
# Windows (cmd)
set EVALS=true
mvnw.cmd test -Dtest=AgenteEvalTest

# Linux o macOS
EVALS=true ./mvnw test -Dtest=AgenteEvalTest
```

Última ejecución registrada: 4 de 4 casos. Es una muestra muy pequeña.

## Limitaciones

- Es un entorno local de aprendizaje, no preparado para producción.
- La API y el servidor MCP no tienen autenticación.
- Las propuestas pendientes se guardan en memoria y se pierden al reiniciar.
- La lista de técnicos está fija en el código.
- Las incidencias no guardan cómo se resolvieron.
- El umbral de similitud (0,60) se ha ajustado con muy pocos ejemplos.
