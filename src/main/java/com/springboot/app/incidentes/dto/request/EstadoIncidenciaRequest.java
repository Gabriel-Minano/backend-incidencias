package com.springboot.app.incidentes.dto.request;

import com.springboot.app.incidentes.enums.EstadoIncidencia;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EstadoIncidenciaRequest(
        @NotNull(message = "El estado es obligatorio")
        EstadoIncidencia estado,

        @Size(max = 20000)
        String solucion
) {

}
