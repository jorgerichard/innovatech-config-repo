package com.innovatech.equipos.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "miembros")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Miembro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long proyectoId;

    private String nombre;

    private String rol;

    private String email;

    private String timezone;
}
