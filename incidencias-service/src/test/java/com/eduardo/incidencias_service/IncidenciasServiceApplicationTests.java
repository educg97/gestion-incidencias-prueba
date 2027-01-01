package com.eduardo.incidencias_service;

import org.junit.jupiter.api.Test;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class IncidenciasServiceApplicationTests {
	
	// Sustituye a Qdrant: el CI no necesita Qdrant ni Ollama
	@MockitoBean
	VectorStore vectorStore;

	@Test
	void contextLoads() {
	}

}
