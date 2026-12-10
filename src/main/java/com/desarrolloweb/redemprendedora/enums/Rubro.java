package com.desarrolloweb.redemprendedora.enums;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Rubros (tipos de emprendimiento) que acepta el sistema.
 * En la base se guarda el nombre (columna USUARIO.TIPO_EMPRENDIMIENTO), por ejemplo "Gastronomía".
 * Es la misma lista que muestra el front en Registro y Perfil (GET /api/rubros).
 * La usa el cupo por rubro de cada feria para contar los stands del mismo rubro.
 */
public enum Rubro {
    GASTRONOMIA("Gastronomía"),
    INDUMENTARIA("Indumentaria"),
    ARTESANIAS("Artesanías"),
    DECORACION("Decoración"),
    COSMETICA_NATURAL("Cosmética natural"),
    PLANTAS("Plantas"),
    ACCESORIOS("Accesorios"),
    OTRO("Otro");

    private final String nombre;

    Rubro(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public static List<String> nombres() {
        return Arrays.stream(values()).map(Rubro::getNombre).toList();
    }

    /**
     * Busca el rubro por nombre sin importar mayúsculas, tildes ni espacios de más
     * ("cosmetica NATURAL" encuentra "Cosmética natural").
     */
    public static Optional<Rubro> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return Optional.empty();
        }
        String buscado = normalizar(texto);
        return Arrays.stream(values())
                .filter(rubro -> normalizar(rubro.nombre).equals(buscado))
                .findFirst();
    }

    private static String normalizar(String texto) {
        String sinTildes = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinTildes.replaceAll("\\s+", " ").toLowerCase();
    }
}