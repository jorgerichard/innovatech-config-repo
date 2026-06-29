package com.innovatech.tareas.service;

import com.innovatech.tareas.model.Tarea;
import com.innovatech.tareas.repository.TareaRepository;
import com.innovatech.tareas.facade.ProyectoClientFacade;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TareaServiceTest {

    @Mock
    TareaRepository repository;

    @Mock
    ProyectoClientFacade proyectoFacade;

    @InjectMocks
    TareaService service;

    @Test
    void actualizarEstadoRechazaEstadoNuloParaEvitarErrorNoControlado() {
        assertThatThrownBy(() -> service.actualizarEstado(1L, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("obligatorio");

        verify(repository, never()).save(any());
    }

    @Test
    void actualizarEstadoNormalizaEstadoValido() {
        Tarea tarea = Tarea.builder().id(1L).estado("PENDING").build();
        when(repository.findById(1L)).thenReturn(Optional.of(tarea));
        when(repository.save(any(Tarea.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Tarea actualizada = service.actualizarEstado(1L, "done");

        assertThat(actualizada.getEstado()).isEqualTo("DONE");
    }
}
