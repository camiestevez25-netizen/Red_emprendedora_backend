package com.desarrolloweb.redemprendedora.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

// Diseño del mapa que arma la organizadora: tamaño de la grilla (celdas de 3 x 3 m)
// y las celdas que no son stands. Todas las demás celdas se convierten en stands.
@Data
public class MapaRequestDTO {

    @NotNull(message = "La cantidad de filas es obligatoria")
    @Min(value = 1, message = "El mapa tiene que tener al menos 1 fila")
    @Max(value = 20, message = "El mapa puede tener hasta 20 filas")
    private Integer filas;

    @NotNull(message = "La cantidad de columnas es obligatoria")
    @Min(value = 1, message = "El mapa tiene que tener al menos 1 columna")
    @Max(value = 20, message = "El mapa puede tener hasta 20 columnas")
    private Integer columnas;

    @Valid
    private List<CeldaRequestDTO> celdas = new ArrayList<>();
}