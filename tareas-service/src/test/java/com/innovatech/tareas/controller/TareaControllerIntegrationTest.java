package com.innovatech.tareas.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.innovatech.tareas.dto.TareaRequest;
import com.innovatech.tareas.model.Tarea;
import com.innovatech.tareas.service.TareaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TareaController.class)
class TareaControllerIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    TareaService service;

    @Test
    void listarTareasPorProyectoRetornaSoloTareasDelProyecto() throws Exception {
        Tarea tarea = Tarea.builder()
                .id(10L)
                .proyectoId(1L)
                .titulo("Validar login")
                .estado("PENDING")
                .build();
        when(service.listarPorProyecto(1L)).thenReturn(List.of(tarea));

        mockMvc.perform(get("/api/tareas/proyecto/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].proyectoId").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Validar login"));
    }

    @Test
    void crearTareaSinProyectoRetornaBadRequest() throws Exception {
        TareaRequest request = new TareaRequest();
        request.setTitulo("Tarea sin proyecto");

        mockMvc.perform(post("/api/tareas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
