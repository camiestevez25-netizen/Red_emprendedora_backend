package com.desarrolloweb.redemprendedora.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.Instant;

@Data
public class StandResponseDTO {
    private Integer idStand;
    private BigDecimal costoStand;
    private Boolean estadoStand;
    private String estadoStandTexto;
    private Integer numeroStand;

    // SIN_PAGO | PENDIENTE | PAGADO | CANCELACION_SOLICITADA
    private String estadoPago;
    // Hasta cuándo se puede pagar una reserva PENDIENTE (hora UTC)
    private Instant reservadoHasta;

    private Integer idEvento;
    private String nombreEvento;
    private String estadoEvento;

    private Long idUsuario;
    private String nombreUsuario;
    private String nombreEmprendimiento;
}