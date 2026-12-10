package com.desarrolloweb.redemprendedora.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Digits;
import jakarta.validation.Valid;

import java.math.BigDecimal;

public class EventoUpdateDTO {

    // Todos los campos son opcionales: solo se modifica lo que venga en el body

    @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
    private String nombre;

    private String fechaInicio;

    private String fechaFin;

    @PositiveOrZero(message = "El precio de la entrada no puede ser negativo")
    private BigDecimal precioEntrada;

    @PositiveOrZero(message = "El precio del stand no puede ser negativo")
    @Digits(integer = 8, fraction = 2, message = "El precio del stand puede tener hasta 8 cifras y 2 decimales")
    private BigDecimal precioStand;

    @Min(value = 1, message = "El cupo por rubro tiene que ser al menos 1")
    @Max(value = 100, message = "El cupo por rubro no puede superar 100")
    private Integer cupoPorRubro;

    // Si viene, se rediseña el mapa (solo si la feria no tiene stands reservados)
    @Valid
    private MapaRequestDTO mapa;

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

    public BigDecimal getPrecioStand() { return precioStand; }
    public void setPrecioStand(BigDecimal precioStand) { this.precioStand = precioStand; }

    public Integer getCupoPorRubro() { return cupoPorRubro; }
    public void setCupoPorRubro(Integer cupoPorRubro) { this.cupoPorRubro = cupoPorRubro; }

    public MapaRequestDTO getMapa() { return mapa; }
    public void setMapa(MapaRequestDTO mapa) { this.mapa = mapa; }

    public Long getIdLocalidad() { return idLocalidad; }
    public void setIdLocalidad(Long idLocalidad) { this.idLocalidad = idLocalidad; }
}
