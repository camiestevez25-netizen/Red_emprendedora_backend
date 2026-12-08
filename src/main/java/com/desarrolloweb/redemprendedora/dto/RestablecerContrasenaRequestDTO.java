package com.desarrolloweb.redemprendedora.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RestablecerContrasenaRequestDTO {
    @NotBlank(message = "El link no es válido")
    private String token;

    @NotBlank(message = "La contraseña nueva es obligatoria")
    @Size(min = 6, max = 50, message = "La contraseña debe tener entre 6 y 50 caracteres")
    private String contrasenaNueva;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getContrasenaNueva() { return contrasenaNueva; }
    public void setContrasenaNueva(String contrasenaNueva) { this.contrasenaNueva = contrasenaNueva; }
}
