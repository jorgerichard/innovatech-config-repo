package com.innovatech.tareas.service;

import com.innovatech.tareas.dto.TareaRequest;
import com.innovatech.tareas.facade.ProyectoClientFacade;
import com.innovatech.tareas.model.Tarea;
import com.innovatech.tareas.repository.TareaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TareaService {

    private static final Set<String> ESTADOS_PERMITIDOS = Set.of("PENDING", "IN_PROGRESS", "DONE", "BLOCKED");

    private final TareaRepository repository;
    private final ProyectoClientFacade proyectoFacade;

    public List<Tarea> listar() {
        return repository.findAll();
    }

    public Tarea buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada con id: " + id));
    }

    public List<Tarea> listarPorProyecto(Long proyectoId) {
        return repository.findByProyectoId(proyectoId);
    }

    public Tarea crear(TareaRequest request) {
        if (!proyectoFacade.existeProyecto(request.getProyectoId())) {
            throw new RuntimeException("El proyecto asociado no existe o no está disponible");
        }

        Tarea tarea = Tarea.builder()
                .proyectoId(request.getProyectoId())
                .titulo(request.getTitulo())
                .descripcion(request.getDescripcion())
                .prioridad(request.getPrioridad() == null ? "MEDIUM" : request.getPrioridad().toUpperCase())
                .estado(request.getEstado() == null ? "PENDING" : request.getEstado().toUpperCase())
                .fechaCreacion(LocalDate.now())
                .build();

        return repository.save(tarea);
    }

    public Tarea actualizarEstado(Long id, String estado) {
        String estadoNormalizado = normalizarEstado(estado);
        Tarea tarea = buscarPorId(id);
        tarea.setEstado(estadoNormalizado);
        return repository.save(tarea);
    }

    private String normalizarEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }

        String estadoNormalizado = estado.trim().toUpperCase();
        if (!ESTADOS_PERMITIDOS.contains(estadoNormalizado)) {
            throw new IllegalArgumentException("Estado no permitido: " + estado);
        }

        return estadoNormalizado;
    }
}
