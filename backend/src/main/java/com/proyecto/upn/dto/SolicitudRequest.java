package com.proyecto.upn.dto;

import com.proyecto.upn.entity.Prioridad;
import jakarta.validation.constraints.*;

public record SolicitudRequest(

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 1000)
        String descripcion,

        @NotNull(message = "La prioridad es obligatoria")
        Prioridad prioridad,

        @NotNull(message = "El equipo es obligatorio")
        @Positive(message = "El ID del equipo debe ser positivo")
        Long equipoId,

        @NotNull(message = "El solicitante es obligatorio")
        @Positive(message = "El ID del solicitante debe ser positivo")
        Long solicitanteId

) {
}