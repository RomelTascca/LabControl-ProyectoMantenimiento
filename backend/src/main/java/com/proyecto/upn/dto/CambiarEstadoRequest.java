package com.proyecto.upn.dto;

import com.proyecto.upn.entity.EstadoSolicitud;
import jakarta.validation.constraints.NotNull;

public record CambiarEstadoRequest(

        @NotNull(message = "El estado es obligatorio")
        EstadoSolicitud estado

) {
}