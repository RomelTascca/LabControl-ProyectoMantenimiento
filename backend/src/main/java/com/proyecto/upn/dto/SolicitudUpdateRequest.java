package com.proyecto.upn.dto;

import com.proyecto.upn.entity.Prioridad;
import jakarta.validation.constraints.*;

public record SolicitudUpdateRequest(

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 1000)
        String descripcion,

        @NotNull(message = "La prioridad es obligatoria")
        Prioridad prioridad

) {
}