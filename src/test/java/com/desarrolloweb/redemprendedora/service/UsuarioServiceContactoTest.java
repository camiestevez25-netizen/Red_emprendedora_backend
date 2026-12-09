package com.desarrolloweb.redemprendedora.service;

import com.desarrolloweb.redemprendedora.dto.ContactoOrganizadorDTO;
import com.desarrolloweb.redemprendedora.entity.Usuario;
import com.desarrolloweb.redemprendedora.entity.UsuarioRol;
import com.desarrolloweb.redemprendedora.enums.RolEnum;
import com.desarrolloweb.redemprendedora.exception.ResourceNotFoundException;
import com.desarrolloweb.redemprendedora.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// Prueba el contacto de la organizadora sin levantar Spring: el repositorio es un mock
class UsuarioServiceContactoTest {

    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final UsuarioServiceImpl servicio = new UsuarioServiceImpl(usuarioRepository, null, null, null, null);

    private Usuario usuario(Long id, RolEnum rol) {
        UsuarioRol usuarioRol = new UsuarioRol();
        usuarioRol.setNombre(rol);
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(id);
        usuario.setNombre("Ana");
        usuario.setEmail("ana@mail.com");
        usuario.setTelefono("2494123456");
        usuario.setRoles(Set.of(usuarioRol));
        return usuario;
    }

    @Test
    void deUnaOrganizadoraDevuelveNombreYTelefono() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(1L, RolEnum.ORGANIZADOR)));

        ContactoOrganizadorDTO contacto = servicio.obtenerContactoOrganizador(1L);

        assertEquals("Ana", contacto.getNombre());
        assertEquals("2494123456", contacto.getTelefono());
    }

    @Test
    void elTelefonoDeUnaEmprendedoraNoSeComparte() {
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuario(2L, RolEnum.EMPRENDEDOR)));

        assertThrows(ResourceNotFoundException.class, () -> servicio.obtenerContactoOrganizador(2L));
    }
}