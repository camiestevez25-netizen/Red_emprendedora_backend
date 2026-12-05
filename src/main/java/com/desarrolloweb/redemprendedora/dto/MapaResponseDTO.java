package com.desarrolloweb.redemprendedora.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

// Respuesta de GET /api/eventos/{id}/mapa
@Data
public class MapaResponseDTO {
    private Integer filas;
    private Integer columnas;

    // true: mapa diseñado por la organizadora.
    // false: feria creada antes del mapa; sus stands se muestran en una grilla simple.
    private boolean aEscala;

    private List<CeldaResponseDTO> celdas = new ArrayList<>();
}