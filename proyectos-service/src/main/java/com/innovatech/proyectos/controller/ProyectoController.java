package com.innovatech.proyectos.controller;

import com.innovatech.proyectos.dto.ProyectoRequest;
import com.innovatech.proyectos.model.Proyecto;
import com.innovatech.proyectos.service.ProyectoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proyectos")
@RequiredArgsConstructor
public class ProyectoController {

    private final ProyectoService service;

    @GetMapping
    public List<Proyecto> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Proyecto buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public Proyecto crear(@Valid @RequestBody ProyectoRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    public Proyecto actualizar(@PathVariable Long id, @Valid @RequestBody ProyectoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
