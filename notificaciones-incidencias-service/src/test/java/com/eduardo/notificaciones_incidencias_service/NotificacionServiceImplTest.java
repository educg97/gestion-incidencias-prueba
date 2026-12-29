package com.eduardo.notificaciones_incidencias_service;

import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import com.eduardo.notificaciones_incidencias_service.model.IncidenciaEvento;
import com.eduardo.notificaciones_incidencias_service.service.NotificacionService;
import com.eduardo.notificaciones_incidencias_service.service.NotificacionServiceImpl;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class NotificacionServiceImplTest {

    private final NotificacionService service = new NotificacionServiceImpl();
    @Mock IncidenciaEvento evento;

    @Test
    void escribeElCorreoAlUsuario(CapturedOutput salida) {
        when(evento.titulo()).thenReturn("Correo");
        when(evento.tipoEvento()).thenReturn("INCIDENCIA_RESUELTA");
        when(evento.usuario()).thenReturn("ana");

        service.notificar(evento);

        assertTrue(salida.getOut().contains("ana"));
    }

    @Test
    void fallaSiElTituloPideFallar() {
        when(evento.titulo()).thenReturn("FALLAR");
        assertThrows(IllegalStateException.class, () -> service.notificar(evento));
    }
}
