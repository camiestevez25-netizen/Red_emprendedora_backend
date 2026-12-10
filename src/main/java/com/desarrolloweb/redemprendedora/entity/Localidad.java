package com.desarrolloweb.redemprendedora.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "localidad")
public class Localidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_localidad")
    private Long idLocalidad;

    @Column(name = "nombre_localidad", nullable = false, length = 50)
    private String nombreLocalidad;

    @Column(name = "provincia_localidad", nullable = false, length = 50)
    private String provinciaLocalidad;

    // Partido al que pertenece (ej: "Rojas"). Distingue localidades con el mismo nombre.
    @Column(name = "partido", length = 50)
    private String partido;

    public Localidad() {}

    public Long getIdLocalidad() { return idLocalidad; }
    public void setIdLocalidad(Long idLocalidad) { this.idLocalidad = idLocalidad; }

    public String getNombreLocalidad() { return nombreLocalidad; }
    public void setNombreLocalidad(String nombreLocalidad) { this.nombreLocalidad = nombreLocalidad; }

    public String getProvinciaLocalidad() { return provinciaLocalidad; }
    public void setProvinciaLocalidad(String provinciaLocalidad) { this.provinciaLocalidad = provinciaLocalidad; }

    public String getPartido() { return partido; }
    public void setPartido(String partido) { this.partido = partido; }

}
