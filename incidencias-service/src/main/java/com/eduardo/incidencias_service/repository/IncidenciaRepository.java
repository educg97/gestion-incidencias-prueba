package com.eduardo.incidencias_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eduardo.incidencias_service.model.Incidencia;

public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {}