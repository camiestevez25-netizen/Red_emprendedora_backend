package com.desarrolloweb.redemprendedora.service;

public interface RecuperacionContrasenaService {

    /** Si el email existe, genera un token y manda el link. Si no existe no hace nada (no se revela). */
    void solicitar(String email);

    /** Valida el token y cambia la contraseña. Tira BusinessRuleException si el link no sirve. */
    void restablecer(String token, String contrasenaNueva);
}
