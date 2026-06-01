package com.icesi.fitnessapp.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "detalle_progreso")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleProgreso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle")
    private Long idDetalle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_registro", nullable = false)
    private RegistroProgreso registroProgreso;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_ejercicio", nullable = false)
    private Ejercicio ejercicio;

    @Column(name = "series_realizadas")
    private Integer seriesRealizadas;

    @Column(name = "repeticiones_realizadas")
    private Integer repeticionesRealizadas;

    @Column(name = "duracion_realizada_seg")
    private Integer duracionRealizadaSeg;
}
