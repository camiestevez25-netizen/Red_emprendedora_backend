package com.desarrolloweb.redemprendedora.enums;

import java.util.Arrays;
import java.util.stream.Collectors;

// Tipos de celda del mapa de stands. Cada celda mide 3 x 3 m.
// STAND se guarda en la tabla STAND; los demás tipos, en la tabla CELDA_MAPA.
public enum TipoCelda {
    STAND("Stand"),
    PASILLO("Pasillo"),
    BANOS("Baños"),
    PATIO_COMIDAS("Patio de comidas"),
    ESCENARIO("Escenario"),
    ENTRADA("Entrada");

    private final String nombre;

    TipoCelda(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    // Busca el tipo por su código, sin importar mayúsculas: "pasillo" y "PASILLO" devuelven PASILLO.
    // Si el texto no corresponde a ningun tipo, devuelve null.
    public static TipoCelda buscarPorCodigo(String texto) {
        if (texto == null) {
            return null;
        }
        for (TipoCelda tipo : TipoCelda.values()) {
            if (tipo.name().equalsIgnoreCase(texto.trim())) {
                return tipo;
            }
        }
        return null;
    }

    // Devuelve "STAND, PASILLO, BANOS, ...", para usar en los mensajes de error
    public static String codigosValidos() {
        return Arrays.stream(values())
                .map(TipoCelda::name)
                .collect(Collectors.joining(", "));
    }
}
