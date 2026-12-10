package com.desarrolloweb.redemprendedora.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.desarrolloweb.redemprendedora.enums.EstadoPago;
import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "stand")
public class Stand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_stand")
    private Integer idStand;

    @Column(name = "costo_stand", precision = 10, scale = 2)
    private BigDecimal costoStand;

    @Column(name = "estado_stand", nullable = false)
    private Boolean estadoStand = true; // true = disponible, false = ocupado

    @Column(name = "numero_stand", nullable = false)
    private Integer numeroStand;

    // Pago con Mercado Pago. Mismo valor inicial que el DEFAULT de la base (Hibernate guarda null si queda vacío)
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_pago", nullable = false, length = 25)
    private EstadoPago estadoPago = EstadoPago.SIN_PAGO;

    // Hasta cuándo tiene la usuaria para pagar una reserva PENDIENTE
    @Column(name = "reservado_hasta")
    private Instant reservadoHasta;

    @Column(name = "id_preferencia_mp", length = 100)
    private String idPreferenciaMp;

    @Column(name = "id_pago_mp", length = 50)
    private String idPagoMp;

    @Column(name = "fecha_pago")
    private Instant fechaPago;

    // Posición en el mapa. Quedan nulas en los stands creados antes del mapa.
    @Column(name = "fila")
    private Integer fila;

    @Column(name = "columna")
    private Integer columna;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_evento")
    private Evento evento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;
}