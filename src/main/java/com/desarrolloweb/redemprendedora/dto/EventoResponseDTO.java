package com.desarrolloweb.redemprendedora.dto;

import java.math.BigDecimal;

public class EventoResponseDTO {

    private Integer id;
    private String nombre;
    private String fechaInicio;
    private String fechaFin;
    private String estado;
    private BigDecimal precioEntrada;
    private boolean entradaGratuita;
    private String precioEntradaTexto;
    private BigDecimal metrosCuadrados;
    private Integer filasMapa;
    private Integer columnasMapa;
    private BigDecimal precioStand;
    private Integer cupoPorRubro;
    private Long idLocalidad;
    private String nombreLocalidad;
    private Long idUsuario;
    private String nombreOrganizador;

    public EventoResponseDTO() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(String fechaInicio) { this.fechaInicio = fechaInicio; }

    public String getFechaFin() { return fechaFin; }
    public void setFechaFin(String fechaFin) { this.fechaFin = fechaFin; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public BigDecimal getPrecioEntrada() { return precioEntrada; }
    public void setPrecioEntrada(BigDecimal precioEntrada) { this.precioEntrada = precioEntrada; }

    public boolean isEntradaGratuita() { return entradaGratuita; }
    public void setEntradaGratuita(boolean entradaGratuita) { this.entradaGratuita = entradaGratuita; }

    public String getPrecioEntradaTexto() { return precioEntradaTexto; }
    public void setPrecioEntradaTexto(String precioEntradaTexto) { this.precioEntradaTexto = precioEntradaTexto; }

    public BigDecimal getMetrosCuadrados() { return metrosCuadrados; }

    public void setMetrosCuadrados(BigDecimal metrosCuadrados) { this.metrosCuadrados = metrosCuadrados; }


    public Integer getFilasMapa() { return filasMapa; }
    public void setFilasMapa(Integer filasMapa) { this.filasMapa = filasMapa; }

    public Integer getColumnasMapa() { return columnasMapa; }
    public void setColumnasMapa(Integer columnasMapa) { this.columnasMapa = columnasMapa; }

    public BigDecimal getPrecioStand() { return precioStand; }
    public void setPrecioStand(BigDecimal precioStand) { this.precioStand = precioStand; }

    public Integer getCupoPorRubro() { return cupoPorRubro; }
    public void setCupoPorRubro(Integer cupoPorRubro) { this.cupoPorRubro = cupoPorRubro; }

    public Long getIdLocalidad() { return idLocalidad; }
    public void setIdLocalidad(Long idLocalidad) { this.idLocalidad = idLocalidad; }

    public String getNombreLocalidad() { return nombreLocalidad; }
    public void setNombreLocalidad(String nombreLocalidad) { this.nombreLocalidad = nombreLocalidad; }

    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public String getNombreOrganizador() { return nombreOrganizador; }
    public void setNombreOrganizador(String nombreOrganizador) { this.nombreOrganizador = nombreOrganizador; }
}
