package com.innovatech.proyectos.factory;

import com.innovatech.proyectos.dto.ProyectoRequest;
import com.innovatech.proyectos.model.Proyecto;

import java.time.LocalDate;

public class ProyectoFactory {

    public static Proyecto crearProyecto(ProyectoRequest request) {
        String tipo = request.getTipo() == null || request.getTipo().isBlank()
                ? "GENERAL"
                : request.getTipo().toUpperCase();

        String estado = request.getEstado() == null || request.getEstado().isBlank()
                ? "PLANNED"
                : request.getEstado().toUpperCase();

        return Proyecto.builder()
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .tipo(tipo)
                .estado(estado)
                .fechaCreacion(LocalDate.now())
                .fechaActualizacion(LocalDate.now())
                .build();
    }
}
