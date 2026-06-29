package com.innovatech.equipos.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.innovatech.equipos.dto.MiembroRequest;
import com.innovatech.equipos.service.MiembroService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MiembroController.class)
class MiembroControllerIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    MiembroService service;

    @Test
    void crearMiembroConEmailInvalidoRetornaBadRequest() throws Exception {
        MiembroRequest request = new MiembroRequest();
        request.setProyectoId(1L);
        request.setNombre("QA Tester");
        request.setEmail("correo-invalido");

        mockMvc.perform(post("/api/equipos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
