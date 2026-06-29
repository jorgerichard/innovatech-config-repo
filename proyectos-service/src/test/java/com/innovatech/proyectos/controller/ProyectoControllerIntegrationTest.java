package com.innovatech.proyectos.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.innovatech.proyectos.dto.ProyectoRequest;
import com.innovatech.proyectos.model.Proyecto;
import com.innovatech.proyectos.service.ProyectoService;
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

@WebMvcTest(ProyectoController.class)
class ProyectoControllerIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    ProyectoService service;

    @Test
    void listarProyectosRetornaJsonValido() throws Exception {
        Proyecto proyecto = Proyecto.builder()
                .id(1L)
                .nombre("Portal Clientes")
                .tipo("WEB")
                .estado("PLANNED")
                .build();
        when(service.listar()).thenReturn(List.of(proyecto));

        mockMvc.perform(get("/api/proyectos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("Portal Clientes"));
    }

    @Test
    void crearProyectoSinNombreRetornaBadRequest() throws Exception {
        ProyectoRequest request = new ProyectoRequest();
        request.setDescripcion("Sin nombre no debe ser aceptado");

        mockMvc.perform(post("/api/proyectos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
