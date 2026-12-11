package com.desarrolloweb.redemprendedora.service;

import com.desarrolloweb.redemprendedora.entity.Evento;
import com.desarrolloweb.redemprendedora.entity.Localidad;
import com.desarrolloweb.redemprendedora.entity.Stand;
import com.desarrolloweb.redemprendedora.entity.Usuario;
import com.desarrolloweb.redemprendedora.repository.EventoRepository;
import com.desarrolloweb.redemprendedora.repository.StandRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Prueba el aviso por mail al cancelar una feria, sin levantar Spring: repositorios y mail son mocks
class EventoServiceCancelacionTest {

    private final EventoRepository eventoRepository = mock(EventoRepository.class);
    private final StandRepository standRepository = mock(StandRepository.class);
    private final MailService mailService = mock(MailService.class);
    private final FotoService fotoService = mock(FotoService.class);
    private final EventoService servicio =
            new EventoService(eventoRepository, standRepository, null, null, null, mailService, fotoService);

    private Evento feria(String estado) {
        Localidad localidad = new Localidad();
        localidad.setNombreLocalidad("Rojas");
        Evento evento = new Evento();
        evento.setIdEvento(7);
        evento.setNombre("Feria de Primavera");
        evento.setFechaInicio("2026-12-15");
        evento.setFechaFin("2026-12-16");
        evento.setEstado(estado);
        evento.setLocalidad(localidad);
        when(eventoRepository.findById(7)).thenReturn(Optional.of(evento));
        return evento;
    }

    private Usuario usuaria(Long id, String nombre, String email) {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(id);
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        return usuario;
    }

    private Stand stand(int numero, Usuario usuario) {
        Stand stand = new Stand();
        stand.setNumeroStand(numero);
        stand.setUsuario(usuario);
        return stand;
    }

    @Test
    void alCancelarLeLlegaUnMailACadaEmprendedoraConSusStands() {
        feria("Activo");
        Usuario ana = usuaria(1L, "Ana", "ana@mail.com");
        Usuario lu = usuaria(2L, "Lu", "lu@mail.com");
        when(standRepository.countOcupadosByEventoId(7)).thenReturn(3L);
        when(standRepository.findOcupadosByEventoId(7))
                .thenReturn(List.of(stand(5, ana), stand(2, lu), stand(3, ana)));

        String mensaje = servicio.eliminar(7);

        assertEquals(true, mensaje.contains("se canceló"));
        verify(mailService).enviarFeriaCancelada("ana@mail.com", "Ana", "Feria de Primavera",
                "del 15/12/2026 al 16/12/2026 en Rojas", List.of(3, 5));
        verify(mailService).enviarFeriaCancelada("lu@mail.com", "Lu", "Feria de Primavera",
                "del 15/12/2026 al 16/12/2026 en Rojas", List.of(2));
        verify(fotoService, never()).borrarTodasDeLaFeria(7); // cancelada: las fotos quedan

    }

    @Test
    void siYaEstabaCanceladaNoVuelveAAvisar() {
        feria("Cancelado");

        assertEquals("La feria ya estaba cancelada", servicio.eliminar(7));
        verify(mailService, never()).enviarFeriaCancelada(anyString(), anyString(), anyString(), anyString(), anyList());
    }

    @Test
    void sinReservasSeBorraConSusFotosYNoSeMandaNingunMail() {
        Evento evento = feria("Activo");
        when(standRepository.countOcupadosByEventoId(7)).thenReturn(0L);
        MapaService mapaService = mock(MapaService.class);
        EventoService conMapa = new EventoService(eventoRepository, standRepository, null, null, mapaService, mailService, fotoService);

        assertEquals("Evento eliminado", conMapa.eliminar(7));
        verify(eventoRepository).delete(evento);
        verify(fotoService).borrarTodasDeLaFeria(7);
        verify(mailService, never()).enviarFeriaCancelada(anyString(), anyString(), anyString(), anyString(), anyList());
    }
}