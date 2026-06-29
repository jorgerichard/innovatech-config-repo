package com.innovatech.equipos.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "proyectos-service")
public interface ProyectoClient {

    @GetMapping("/api/proyectos/{id}")
    Map<String, Object> buscarProyecto(@PathVariable("id") Long id);
}
