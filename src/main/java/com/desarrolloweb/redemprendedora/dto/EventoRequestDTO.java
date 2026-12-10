package com.desarrolloweb.redemprendedora.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Digits;
import jakarta.validation.Valid;
import java.math.BigDecimal;

public class EventoRequestDTO {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
    private String nombre;

    @NotBlank(message = "La fecha de inicio es obligatoria")
    private String fechaInicio;

    @NotBlank(message = "La fecha de finalización es obligatoria")
    private String fechaFin;

    @PositiveOrZero(message = "El precio de la entrada no puede ser negativo")
    private BigDecimal precioEntrada;

    // Los metros cuadrados ya no se cargan: se calculan con el mapa (filas x columnas x 9)

    @NotNull(message = "El precio del stand es obligatorio")
    @PositiveOrZero(message = "El precio del stand no puede ser negativo")
    @Digits(integer = 8, fraction = 2, message = "El precio del stand puede tener hasta 8 cifras y 2 decimales")
    private BigDecimal precioStand;

    // Opcional: si no viene, el cupo es 3
    @Min(value = 1, message = "El cupo por rubro tiene que ser al menos 1")
    @Max(value = 100, message = "El cupo por rubro no puede superar 100")
    private Integer cupoPorRubro;

    @NotNull(message = "El mapa es obligatorio")
    @Valid
    private MapaRequestDTO mapa;

    @NotNull(message = "La localidad es obligatoria")
    private Long idLocalidad;

    public EventoRequestDTO() {}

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
