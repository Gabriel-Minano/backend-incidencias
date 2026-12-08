package com.springboot.app.incidentes.dto.request;

import com.springboot.app.incidentes.enums.Prioridad;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record IncidenciaRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 150)
        String titulo,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 20000)
        String descripcion,

        @NotNull(message = "La prioridad es obligatoria")
        Prioridad prioridad,

        @NotNull(message = "La categoría es obligatoria")
        @Positive(message = "El ID de categoría debe ser positivo")
        Long idCategoria
) {

}
