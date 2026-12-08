package com.springboot.app.incidentes.dto.response;

import com.springboot.app.incidentes.enums.EstadoIncidencia;
import com.springboot.app.incidentes.enums.Prioridad;

import java.time.LocalDateTime;

public record IncidenciaResponse(
        Long id,
        String titulo,
        String descripcion,
        Prioridad prioridad,
        EstadoIncidencia estado,
        LocalDateTime fechaRegistro,
        LocalDateTime fechaResolucion,
        String solucion,
        CategoriaResponse categoria,
        UsuarioResponse usuario
) {

}
