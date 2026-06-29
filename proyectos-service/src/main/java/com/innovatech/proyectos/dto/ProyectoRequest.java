package com.innovatech.proyectos.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProyectoRequest {

    @NotBlank(message = "El nombre del proyecto es obligatorio")
    private String nombre;

    private String descripcion;

    private String tipo;

    private String estado;
}
