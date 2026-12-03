package com.desarrolloweb.redemprendedora.entity;

import com.desarrolloweb.redemprendedora.enums.TipoCelda;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Celda del mapa que no es un stand: pasillo, baños, patio de comidas, escenario o entrada.
// Las celdas de tipo stand están en la tabla STAND, con su fila y columna.
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "celda_mapa",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_evento", "fila", "columna"}))
public class CeldaMapa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_celda")
    private Integer idCelda;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_evento", nullable = false)
    private Evento evento;

    @Column(name = "fila", nullable = false)
    private Integer fila;

    @Column(name = "columna", nullable = false)
    private Integer columna;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 30)
    private TipoCelda tipo;
}