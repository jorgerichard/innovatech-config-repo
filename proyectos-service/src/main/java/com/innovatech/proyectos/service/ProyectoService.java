package com.innovatech.proyectos.service;

import com.innovatech.proyectos.dto.ProyectoRequest;
import com.innovatech.proyectos.factory.ProyectoFactory;
import com.innovatech.proyectos.model.Proyecto;
import com.innovatech.proyectos.repository.ProyectoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProyectoService {

    private final ProyectoRepository repository;

    public List<Proyecto> listar() {
        return repository.findAll();
    }

    public Proyecto buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado con id: " + id));
    }

    public Proyecto crear(ProyectoRequest request) {
        Proyecto proyecto = ProyectoFactory.crearProyecto(request);
        return repository.save(proyecto);
    }

    public Proyecto actualizar(Long id, ProyectoRequest request) {
        Proyecto proyecto = buscarPorId(id);

        proyecto.setNombre(request.getNombre());
        proyecto.setDescripcion(request.getDescripcion());
        proyecto.setTipo(request.getTipo());
        proyecto.setEstado(request.getEstado());
        proyecto.setFechaActualizacion(LocalDate.now());

        return repository.save(proyecto);
    }

    public void eliminar(Long id) {
        Proyecto proyecto = buscarPorId(id);
        repository.delete(proyecto);
    }
}
