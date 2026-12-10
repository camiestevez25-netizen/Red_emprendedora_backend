package com.desarrolloweb.redemprendedora.service;

import com.desarrolloweb.redemprendedora.entity.Usuario;
import java.util.List;

/**
 * Servicio de mail compartido. Todas los mails del sistema pasan por aca.
 *
 * Para un mail nuevo: armar el cuerpo con armarPlantilla(...) y mandarlo con enviar(...).
 * El envio es asincronico: si el SMTP falla se registra en el log y la operacion
 * que lo disparo (registro, reserva, etc.) sigue normalmente.
 */
public interface MailService {

    /** Manda un mail HTML. Es asincronico y nunca tira excepcion. */
    void enviar(String para, String asunto, String html);

    /**
     * Arma el HTML con el diseño comun de Red Emprendedora.
     * @param titulo     titulo grande del mail (se escapa)
     * @param parrafos   texto del mail, un parrafo por elemento (se escapan)
     * @param textoBoton texto del boton, o null si no lleva boton
     * @param linkBoton  link del boton, o null si no lleva boton
     */
    String armarPlantilla(String titulo, String[] parrafos, String textoBoton, String linkBoton);

    void enviarBienvenida(Usuario usuario);

    void enviarRecuperacionContrasena(Usuario usuario, String link, long minutosValidez);

    void enviarContrasenaCambiada(Usuario usuario);

    /**
     * Aviso a una emprededora de que se canceló una feria donde tenia stands reservados.
     * Recibe textos y no entiedades porque corre en otro hilo, fuera de la transaccion.
     * @param cuandoYDonde por ejempo "el 15/12/2026" en Rojas"
     */
    void enviarFeriaCancelada(String para, String nombre, String nombreFeria, String cuandoYDonde,
                              List<Integer> numerosStand);
}
