package com.innovatech.equipos.adapter;

import com.innovatech.equipos.client.ProyectoClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class ProyectoServiceAdapter {

    private final ProyectoClient proyectoClient;

    @CircuitBreaker(name = "proyectosServiceCB", fallbackMethod = "existeProyectoFallback")
    public boolean existeProyecto(Long proyectoId) {
        proyectoClient.buscarProyecto(proyectoId);
        return true;
    }

    public boolean existeProyectoFallback(Long proyectoId, Throwable throwable) {
        return false;
    }

    @CircuitBreaker(name = "proyectosServiceCB", fallbackMethod = "obtenerNombreProyectoFallback")
    public String obtenerNombreProyecto(Long proyectoId) {
        Map<String, Object> proyecto = proyectoClient.buscarProyecto(proyectoId);
        return String.valueOf(proyecto.get("nombre"));
    }

    public String obtenerNombreProyectoFallback(Long proyectoId, Throwable throwable) {
        return "Proyecto no disponible";
    }
}
