package com.innovatech.equipos.repository;

import com.innovatech.equipos.model.Miembro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MiembroRepository extends JpaRepository<Miembro, Long> {

    List<Miembro> findByProyectoId(Long proyectoId);
}
