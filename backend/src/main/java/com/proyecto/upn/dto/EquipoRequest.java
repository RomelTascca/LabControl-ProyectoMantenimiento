package com.proyecto.upn.dto;

import com.proyecto.upn.entity.EstadoEquipo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record EquipoRequest(

        @NotBlank(message = "El código patrimonial es obligatorio")
        @Size(max = 50)
        String codigoPatrimonial,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100)
        String nombre,

        @Size(max = 80)
        String marca,

        @Size(max = 80)
        String modelo,

        @NotNull(message = "El estado es obligatorio")
        EstadoEquipo estado,

        @NotNull(message = "El laboratorio es obligatorio")
        @Positive(message = "El ID del laboratorio debe ser positivo")
        Long laboratorioId

) {
}