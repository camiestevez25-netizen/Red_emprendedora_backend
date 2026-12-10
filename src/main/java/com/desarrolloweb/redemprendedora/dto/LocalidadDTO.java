package com.desarrolloweb.redemprendedora.dto;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class LocalidadDTO {

    // Letras (con tildes y diéresis), números, espacios y los signos que usan
    // los nombres oficiales: "25 de Mayo", "José C. Paz", "O'Higgins",
    // "Necochea - Quequén", "Barrio Los Pioneros (Barrio Tavella)", "Dique N° 1".
    // Tiene que tener al menos una letra (no se acepta "123").
    public static final String NOMBRE_VALIDO =
            "^(?=.*[A-Za-zÁÉÍÓÚÜÑáéíóúüñ])[A-Za-zÁÉÍÓÚÜÑáéíóúüñ0-9\\s.'’()°-]+$";

    private Long idLocalidad;

    @NotBlank(message = "El nombre de la localidad es obligatorio")
    @Size(max = 50, message = "El nombre de la localidad no puede superar los 50 caracteres")
    @Pattern(regexp = NOMBRE_VALIDO,
            message = "El nombre de la localidad tiene caracteres no permitidos")
    private String nombreLocalidad;

    @NotBlank(message = "El nombre de la provincia es obligatorio")
    @Size(max = 50, message = "El nombre de la provincia no puede superar los 50 caracteres")
    @Pattern(regexp = NOMBRE_VALIDO,
            message = "El nombre de la provincia tiene caracteres no permitidos")
    private String provinciaLocalidad;

    @NotBlank(message = "El partido es obligatorio")
    @Size(max = 50, message = "El partido no puede superar los 50 caracteres")
    @Pattern(regexp = NOMBRE_VALIDO,
            message = "El partido tiene caracteres no permitidos")
    private String partido;

    public LocalidadDTO() {}

    public LocalidadDTO(Long idLocalidad, String nombreLocalidad, String provinciaLocalidad, String partido) {
        this.idLocalidad = idLocalidad;
        this.nombreLocalidad = nombreLocalidad;
        this.provinciaLocalidad = provinciaLocalidad;
        this.partido = partido;
    }

    public Long getIdLocalidad() { return idLocalidad; }
    public void setIdLocalidad(Long idLocalidad) { this.idLocalidad = idLocalidad; }

    public String getNombreLocalidad() { return nombreLocalidad; }
    public void setNombreLocalidad(String nombreLocalidad) { this.nombreLocalidad = nombreLocalidad; }

    public String getProvinciaLocalidad() { return provinciaLocalidad; }
    public void setProvinciaLocalidad(String provinciaLocalidad) { this.provinciaLocalidad = provinciaLocalidad; }

    public String getPartido() { return partido; }
    public void setPartido(String partido) { this.partido = partido; }
}