package com.eduardo.notificaciones_incidencias_service.service;

import com.eduardo.notificaciones_incidencias_service.model.IncidenciaEvento;

public interface NotificacionService {
    void notificar(IncidenciaEvento evento);
}
