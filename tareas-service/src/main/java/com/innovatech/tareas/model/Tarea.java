package com.innovatech.tareas.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "tareas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tarea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long proyectoId;

    private String titulo;

    @Column(length = 1000)
    private String descripcion;

    private String prioridad;

    private String estado;

    private LocalDate fechaCreacion;
}
