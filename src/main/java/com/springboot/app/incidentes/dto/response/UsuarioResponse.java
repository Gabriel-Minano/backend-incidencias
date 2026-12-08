package com.springboot.app.incidentes.dto.response;

import java.util.Set;

public record UsuarioResponse(
        Integer id,
        String nombre,
        String apellido,
        String email,
        Boolean activo,
        Set<String> roles
) {

}
