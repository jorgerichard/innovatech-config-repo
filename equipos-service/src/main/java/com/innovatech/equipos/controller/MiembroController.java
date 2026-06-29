package com.innovatech.equipos.controller;

import com.innovatech.equipos.dto.MiembroRequest;
import com.innovatech.equipos.model.Miembro;
import com.innovatech.equipos.service.MiembroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipos")
@RequiredArgsConstructor
public class MiembroController {

    private final MiembroService service;

    @GetMapping
    public List<Miembro> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Miembro buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/proyecto/{proyectoId}")
    public List<Miembro> listarPorProyecto(@PathVariable Long proyectoId) {
        return service.listarPorProyecto(proyectoId);
    }

    @PostMapping
    public Miembro crear(@Valid @RequestBody MiembroRequest request) {
        return service.crear(request);
    }
}
