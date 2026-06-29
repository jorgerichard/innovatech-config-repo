package com.innovatech.bff.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

@FeignClient(name = "equipos-service")
public interface EquipoClient {

    @GetMapping("/api/equipos")
    List<Map<String, Object>> listar();
}
