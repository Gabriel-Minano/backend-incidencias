package com.springboot.app.incidentes.dto.response;

public record CategoriaResponse(
        Long id,
        String nombre,
        String descripcion,
        Boolean activo
) {

}
