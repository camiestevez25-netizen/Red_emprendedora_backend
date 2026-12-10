package com.desarrolloweb.redemprendedora.service;

import com.desarrolloweb.redemprendedora.entity.Evento;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

//Prueba el estado calculado sin levantar Spring ni la base: estadoActual no usa los repositorios
class EventoServiceEstadoTest {

    private final EventoService servicio = new EventoService(null, null, null, null, null, null, null);
    private final LocalDate hoy = LocalDate.of(2026, 12, 9);

    private Evento feria(String estado, String fechaFin) {
        Evento evento = new Evento();
        evento.setEstado(estado);
        evento.setFechaFin(fechaFin);
        return evento;
    }

    @Test
    void unaFeriaActivaQueYaTerminoEstaFinalizada() {
        assertEquals("Finalizado", servicio.estadoActual(feria("Activo", "2026-12-1"), hoy));
    }

    @Test
    void unaFeriaAgotadaQueYaTerminoEstaFinalizada() {
        assertEquals("Finalizado", servicio.estadoActual(feria("Agotado", "2026-12-08"), hoy));
    }

    @Test
    void elUltimoDiaTodaviaNoEstaFinalizada() {
        assertEquals("Activo", servicio.estadoActual(feria("Activo", "2026-12-9"), hoy));
    }

    @Test
    void unaFeriaCanceladaSigueCanceladaAunqueHayaTerminado() {
        assertEquals("Cancelado", servicio.estadoActual(feria("Cancelado", "2026-1-1"), hoy));
    }

    @Test
    void conUnaFechaMalCagadaSeMuestraElEstadoGuardado() {
        assertEquals("Activo", servicio.estadoActual(feria("Activo", "1 de diciembre"), hoy));
    }
}
