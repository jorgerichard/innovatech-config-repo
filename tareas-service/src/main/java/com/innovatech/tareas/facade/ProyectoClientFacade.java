package com.innovatech.tareas.facade;

import com.innovatech.tareas.client.ProyectoClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProyectoClientFacade {

    private final ProyectoClient proyectoClient;

    @CircuitBreaker(name = "proyectosServiceCB", fallbackMethod = "existeProyectoFallback")
    public boolean existeProyecto(Long proyectoId) {
        proyectoClient.buscarProyecto(proyectoId);
        return true;
    }

    public boolean existeProyectoFallback(Long proyectoId, Throwable throwable) {
        return false;
    }
}
