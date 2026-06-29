package com.innovatech.bff.controller;

import com.innovatech.bff.service.DashboardAggregatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bff")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardAggregatorService aggregatorService;

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        List<Map<String, Object>> proyectos = aggregatorService.obtenerProyectos();
        List<Map<String, Object>> tareas = aggregatorService.obtenerTareas();
        List<Map<String, Object>> miembros = aggregatorService.obtenerMiembros();

        long tareasActivas = tareas.stream()
                .filter(t -> !"DONE".equalsIgnoreCase(String.valueOf(t.get("estado"))))
                .count();

        Map<String, Object> response = new HashMap<>();
        response.put("totalProjects", proyectos.size());
        response.put("activeTasks", tareasActivas);
        response.put("teamMembers", miembros.size());
        response.put("recentProjects", proyectos);

        return response;
    }
}
