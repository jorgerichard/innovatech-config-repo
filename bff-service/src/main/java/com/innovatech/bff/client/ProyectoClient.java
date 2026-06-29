package com.innovatech.bff.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

@FeignClient(name = "proyectos-service")
public interface ProyectoClient {

    @GetMapping("/api/proyectos")
    List<Map<String, Object>> listar();
}
