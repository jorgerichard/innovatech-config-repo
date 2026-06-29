package com.innovatech.tareas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TareaRequest {

    @NotNull(message = "El ID del proyecto es obligatorio")
    private Long proyectoId;

    @NotBlank(message = "El título es obligatorio")
    private String titulo;

    private String descripcion;

    private String prioridad;

    private String estado;
}
