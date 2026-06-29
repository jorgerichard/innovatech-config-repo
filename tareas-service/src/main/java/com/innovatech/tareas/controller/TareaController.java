package com.innovatech.tareas.controller;

import com.innovatech.tareas.dto.TareaRequest;
import com.innovatech.tareas.model.Tarea;
import com.innovatech.tareas.service.TareaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tareas")
@RequiredArgsConstructor
public class TareaController {

    private final TareaService service;

    @GetMapping
    public List<Tarea> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Tarea buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/proyecto/{proyectoId}")
    public List<Tarea> listarPorProyecto(@PathVariable Long proyectoId) {
        return service.listarPorProyecto(proyectoId);
    }

    @PostMapping
    public Tarea crear(@Valid @RequestBody TareaRequest request) {
        return service.crear(request);
    }

    @PatchMapping("/{id}/estado")
    public Tarea actualizarEstado(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return service.actualizarEstado(id, body.get("estado"));
    }
}
