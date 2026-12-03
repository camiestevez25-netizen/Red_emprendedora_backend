package com.desarrolloweb.redemprendedora.dto;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class EventoUpdateDTO {

    // Todos los campos son opcionales: solo se modifica lo que venga en el body

    @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
    private String nombre;

    private String fechaInicio;

    private String fechaFin;

    @PositiveOrZero(message = "El precio de la entrada no puede ser negativo")
    private BigDecimal precioEntrada;

    @Positive(message = "Los metros cuadrados tienen que ser mayores a 0")
    @Digits(integer = 8, fraction = 2, message = "Los metros cuadrados pueden tener hasta 8 cifras y 2 decimales")
    private BigDecimal metrosCuadrados;

    private Long idLocalidad;

    public EventoUpdateDTO() {
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(String fechaInicio) { this.fechaInicio = fechaInicio; }

    public String getFechaFin() { return fechaFin; }
    public void setFechaFin(String fechaFin) { this.fechaFin = fechaFin; }

    public BigDecimal getPrecioEntrada() { return precioEntrada; }
    public void setPrecioEntrada(BigDecimal precioEntrada) { this.precioEntrada = precioEntrada; }

    public BigDecimal getMetrosCuadrados() { return metrosCuadrados; }

    public void setMetrosCuadrados(BigDecimal metrosCuadrados) { this.metrosCuadrados = metrosCuadrados; }

    public Long getIdLocalidad() { return idLocalidad; }
    public void setIdLocalidad(Long idLocalidad) { this.idLocalidad = idLocalidad; }
}
