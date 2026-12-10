package com.desarrolloweb.redemprendedora.controller;

import com.desarrolloweb.redemprendedora.enums.Rubro;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rubros")
public class RubroController {

    // GET /api/rubros  ->  ["Gastronomía", "Indumentaria", ...]
    // Público: lo usa el Registro antes de tener sesión
    @GetMapping
    public ResponseEntity<List<String>> listar() {
        return ResponseEntity.ok(Rubro.nombres());
    }
}