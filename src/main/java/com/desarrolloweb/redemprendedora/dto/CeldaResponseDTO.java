package com.desarrolloweb.redemprendedora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

// Una celda del mapa tal como la recibe el front.
// Los datos del stand solo vienen en las celdas STAND; nombreEspacio solo en las demás.
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CeldaResponseDTO {
    private Integer fila;
    private Integer columna;
    private String tipo;

    private Integer idStand;
    private Integer numeroStand;
    private Boolean estadoStand;

    private String nombreEspacio;
}