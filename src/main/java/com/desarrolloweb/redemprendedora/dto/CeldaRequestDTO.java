package com.desarrolloweb.redemprendedora.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

// Una celda del mapa que NO es stand (pasillo, baños, patio de comidas, escenario o entrada).
// Las celdas que no se mandan son stands.
@Data
public class CeldaRequestDTO {

    @NotNull(message = "La fila de la celda es obligatoria")
    private Integer fila;

    @NotNull(message = "La columna de la celda es obligatoria")
    private Integer columna;

    @NotBlank(message = "El tipo de la celda es obligatorio")
    private String tipo;
}