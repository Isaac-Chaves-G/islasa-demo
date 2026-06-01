package com.icesi.fitnessapp.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "registro_progreso")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroProgreso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_registro")
    private Long idRegistro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_rutina", nullable = false)
    private Rutina rutina;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "nivel_esfuerzo")
    private Integer nivelEsfuerzo; // 1-10

    @Column(name = "minutos_completados")
    private Integer minutosCompletados;

    @Column(name = "notas", columnDefinition = "TEXT")
    private String notas;

    @OneToMany(mappedBy = "registroProgreso", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DetalleProgreso> detalles = new ArrayList<>();
}
