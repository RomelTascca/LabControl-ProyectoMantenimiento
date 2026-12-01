package com.proyecto.upn.dto;

import com.proyecto.upn.entity.Equipo;
import com.proyecto.upn.entity.EstadoEquipo;

public record EquipoResponse(
        Long id,
        String codigoPatrimonial,
        String nombre,
        String marca,
        String modelo,
        EstadoEquipo estado,
        Long laboratorioId
) {

    public static EquipoResponse from(Equipo equipo) {

        return new EquipoResponse(
                equipo.getId(),
                equipo.getCodigoPatrimonial(),
                equipo.getNombre(),
                equipo.getMarca(),
                equipo.getModelo(),
                equipo.getEstado(),
                equipo.getLaboratorio().getId()
        );
    }
}