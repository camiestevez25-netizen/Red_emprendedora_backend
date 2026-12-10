package com.desarrolloweb.redemprendedora.enums;

// Estado del pago de un stand reservado (se guarda como texto en stand.estado_pago)
public enum EstadoPago {
    SIN_PAGO,               // stand libre (o reserva anterior al pago)
    PENDIENTE,              // reservado: tiene un plazo para pagar; si vence, vuelve a estar libre
    PAGADO,                 // Mercado Pago confirmó el pago
    CANCELACION_SOLICITADA  // ya pagado: la usuaria pidió cancelar y la organizadora tiene que decidir
}
