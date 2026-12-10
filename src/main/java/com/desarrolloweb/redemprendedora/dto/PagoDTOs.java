package com.desarrolloweb.redemprendedora.dto;

import java.util.List;

// Respuestas del pago y del cupo por rubro. Son records: solo llevan datos.
public final class PagoDTOs {

    private PagoDTOs() {}

    // Link de Mercado Pago al que se redirige a la usuaria para pagar
    public record PreferenciaPago(String idPreferencia, String initPoint, String sandboxInitPoint) {}

    // Resultado de consultar un pago a Mercado Pago. stand viene solo si el pago está aprobado
    public record ResultadoPago(String estadoMp, StandResponseDTO stand) {}

    public record CupoRubro(String rubro, long ocupados, int cupo, long disponibles) {}

    // cupoPorRubro es el máximo de la feria. rubros trae solo los que ya tienen algún stand reservado;
    // "Otro" no tiene cupo y no aparece
    public record CuposEvento(int cupoPorRubro, List<CupoRubro> rubros) {}
}
