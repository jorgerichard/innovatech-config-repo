package com.innovatech.bff.service;

import com.innovatech.bff.client.EquipoClient;
import com.innovatech.bff.client.ProyectoClient;
import com.innovatech.bff.client.TareaClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardAggregatorService {

    private final ProyectoClient proyectoClient;
    private final TareaClient tareaClient;
    private final EquipoClient equipoClient;

    @CircuitBreaker(name = "proyectosServiceCB", fallbackMethod = "obtenerProyectosFallback")
    public List<Map<String, Object>> obtenerProyectos() {
        return proyectoClient.listar();
    }

    public List<Map<String, Object>> obtenerProyectosFallback(Throwable throwable) {
        return List.of();
    }

    @CircuitBreaker(name = "tareasServiceCB", fallbackMethod = "obtenerTareasFallback")
    public List<Map<String, Object>> obtenerTareas() {
        return tareaClient.listar();
    }

    public List<Map<String, Object>> obtenerTareasFallback(Throwable throwable) {
        return List.of();
    }

    @CircuitBreaker(name = "equiposServiceCB", fallbackMethod = "obtenerMiembrosFallback")
    public List<Map<String, Object>> obtenerMiembros() {
        return equipoClient.listar();
    }

    public List<Map<String, Object>> obtenerMiembrosFallback(Throwable throwable) {
        return List.of();
    }
}
