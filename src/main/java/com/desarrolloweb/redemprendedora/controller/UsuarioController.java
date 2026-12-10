package com.desarrolloweb.redemprendedora.controller;

import com.desarrolloweb.redemprendedora.dto.UsuarioRequestDTO;
import com.desarrolloweb.redemprendedora.dto.UsuarioResponseDTO;
import com.desarrolloweb.redemprendedora.service.UsuarioService;
import com.desarrolloweb.redemprendedora.dto.ContactoOrganizadorDTO;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> crear(@Valid @RequestBody UsuarioRequestDTO dto) {
        UsuarioResponseDTO creado = usuarioService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // Los datos completos (email, telefono, direccion) solo los ve la misma usuaria (Perfil)
    @GetMapping("/{id}")
    @PreAuthorize("@seguridad.esMismoUsuario(#id, authentication)")
    public ResponseEntity<UsuarioResponseDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtenerPorId(id));
    }

    // Nombre y telefono de una organizadora, para el whatsapp del detalle de feria (con sesion)
    @GetMapping("/{id}/contacto")
    public ResponseEntity<ContactoOrganizadorDTO> obtenerContacto(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtenerContactoOrganizador(id));
    }


    // Cada usuario solo puede editar su propia cuenta
    @PutMapping("/{id}")
    @PreAuthorize("@seguridad.esMismoUsuario(#id, authentication)")
    public ResponseEntity<UsuarioResponseDTO> actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequestDTO dto) {
        return ResponseEntity.ok(usuarioService.actualizar(id, dto));
    }

    // Cada usuario solo puede eliminar su propia cuenta
    @DeleteMapping("/{id}")
    @PreAuthorize("@seguridad.esMismoUsuario(#id, authentication)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        usuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}