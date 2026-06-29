package com.innovatech.equipos.service;

import com.innovatech.equipos.adapter.ProyectoServiceAdapter;
import com.innovatech.equipos.dto.MiembroRequest;
import com.innovatech.equipos.model.Miembro;
import com.innovatech.equipos.repository.MiembroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MiembroService {

    private final MiembroRepository repository;
    private final ProyectoServiceAdapter proyectoAdapter;

    public List<Miembro> listar() {
        return repository.findAll();
    }

    public Miembro buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Miembro no encontrado con id: " + id));
    }

    public List<Miembro> listarPorProyecto(Long proyectoId) {
        return repository.findByProyectoId(proyectoId);
    }

    public Miembro crear(MiembroRequest request) {
        if (!proyectoAdapter.existeProyecto(request.getProyectoId())) {
            throw new RuntimeException("El proyecto asociado no existe o no está disponible");
        }

        Miembro miembro = Miembro.builder()
                .proyectoId(request.getProyectoId())
                .nombre(request.getNombre())
                .rol(request.getRol())
                .email(request.getEmail())
                .timezone(request.getTimezone())
                .build();

        return repository.save(miembro);
    }
}
