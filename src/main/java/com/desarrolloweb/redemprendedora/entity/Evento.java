package com.desarrolloweb.redemprendedora.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "evento")
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evento")
    private Integer idEvento;

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "fecha_inicio", nullable = false, length = 25)
    private String fechaInicio;

    @Column(name = "fecha_fin", nullable = false, length = 25)
    private String fechaFin;

    @Column(name = "estado", nullable = false, length = 50)
    private String estado;

    @Column(name = "precio_entrada", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioEntrada;

    @Column(name = "metros_cuadrados", nullable = false, precision = 10, scale = 2)
    private BigDecimal metrosCuadrados;

    // Tamaño del mapa en celdas de 3 x 3 m. Quedan nulos en las ferias creadas antes del mapa.
    @Column(name = "filas_mapa")
    private Integer filasMapa;

    @Column(name = "columnas_mapa")
    private Integer columnasMapa;

    // Precio único de los stands de la feria
    @Column(name = "precio_stand", precision = 10, scale = 2)
    private BigDecimal precioStand;

    // Máximo de stands del mismo rubro por feria (lo puede cambiar la organizadora). Igual al DEFAULT de la base
    @Column(name = "cupo_por_rubro", nullable = false)
    private Integer cupoPorRubro = 3;

    @ManyToOne
    @JoinColumn(name = "id_localidad")
    private Localidad localidad;

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    public Evento() {
    }

    public Integer getCupoPorRubro() { return cupoPorRubro; }
    public void setCupoPorRubro(Integer cupoPorRubro) { this.cupoPorRubro = cupoPorRubro; }

    public Integer getIdEvento() { return idEvento; }
    public void setIdEvento(Integer idEvento) { this.idEvento = idEvento; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getFechaInicio() { return fechaInicio; }

    public void setFechaInicio(String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getFechaFin() { return fechaFin; }
    public void setFechaFin(String fechaFin) { this.fechaFin = fechaFin; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public BigDecimal getPrecioEntrada() { return precioEntrada; }
    public void setPrecioEntrada(BigDecimal precioEntrada) { this.precioEntrada = precioEntrada; }

    public BigDecimal getMetrosCuadrados() { return metrosCuadrados; }
    public void setMetrosCuadrados(BigDecimal metrosCuadrados) { this.metrosCuadrados = metrosCuadrados; }

    public Integer getFilasMapa() { return filasMapa; }
    public void setFilasMapa(Integer filasMapa) { this.filasMapa = filasMapa; }

    public Integer getColumnasMapa() { return columnasMapa; }
    public void setColumnasMapa(Integer columnasMapa) { this.columnasMapa = columnasMapa; }

    public BigDecimal getPrecioStand() { return precioStand; }
    public void setPrecioStand(BigDecimal precioStand) { this.precioStand = precioStand; }

    public Localidad getLocalidad() { return localidad; }
    public void setLocalidad(Localidad localidad) { this.localidad = localidad; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

}