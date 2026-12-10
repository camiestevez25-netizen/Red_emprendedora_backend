package com.desarrolloweb.redemprendedora.controller;

import com.desarrolloweb.redemprendedora.dto.FotoResponseDTO;
import com.desarrolloweb.redemprendedora.service.FotoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

// Fotos de las ferias (máximo 10 por feria, guardadas en Cloudinary)
@RestController
@RequestMapping("/api")
public class FotoController {

    private final FotoService fotoService;

    public FotoController(FotoService fotoService) {
        this.fotoService = fotoService;
    }

    // Cualquiera puede ver las fotos (GET /api/eventos/** ya es público en SecurityConfig)
    @GetMapping("/eventos/{idEvento}/fotos")
    public ResponseEntity<List<FotoResponseDTO>> listar(@PathVariable Integer idEvento) {
        return ResponseEntity.ok(fotoService.listar(idEvento));
    }

    // Sube una foto (multipart, campo "archivo"): la organizadora o una emprendedora con stand en la feria
    @PostMapping(value = "/eventos/{idEvento}/fotos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("@fotoService.puedeSubir(#idEvento, authentication)")
    public ResponseEntity<FotoResponseDTO> subir(@PathVariable Integer idEvento,
                                                 @RequestParam("archivo") MultipartFile archivo,
                                                 Authentication authentication) {
        return new ResponseEntity<>(fotoService.subir(idEvento, archivo, authentication.getName()), HttpStatus.CREATED);
    }

    // Borra una foto: quien la subió o la organizadora de la feria
    @DeleteMapping("/fotos/{idFoto}")
    @PreAuthorize("@fotoService.puedeBorrar(#idFoto, authentication)")
    public ResponseEntity<Void> borrar(@PathVariable Integer idFoto) {
        fotoService.borrar(idFoto);
        return ResponseEntity.noContent().build();
    }
}
