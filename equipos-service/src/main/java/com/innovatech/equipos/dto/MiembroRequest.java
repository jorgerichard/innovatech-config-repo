package com.innovatech.equipos.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MiembroRequest {

    @NotNull(message = "El ID del proyecto es obligatorio")
    private Long proyectoId;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    private String rol;

    @Email(message = "El email no tiene formato válido")
    private String email;

    private String timezone;
}
