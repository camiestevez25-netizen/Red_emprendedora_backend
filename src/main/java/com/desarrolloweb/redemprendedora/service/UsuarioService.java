package com.desarrolloweb.redemprendedora.service;

import com.desarrolloweb.redemprendedora.dto.ContactoOrganizadorDTO;
import com.desarrolloweb.redemprendedora.dto.UsuarioRequestDTO;
import com.desarrolloweb.redemprendedora.dto.UsuarioResponseDTO;

public interface UsuarioService {
    UsuarioResponseDTO crear(UsuarioRequestDTO dto);
    UsuarioResponseDTO obtenerPorId(Long id);
    ContactoOrganizadorDTO obtenerContactoOrganizador(Long id);
    UsuarioResponseDTO actualizar(Long id, UsuarioRequestDTO dto);
    void eliminar(Long id);
}