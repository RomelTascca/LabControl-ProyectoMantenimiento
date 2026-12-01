package com.proyecto.upn.dto;

import com.proyecto.upn.entity.Laboratorio;

public record LaboratorioResponse(
        Long id,
        String codigo,
        String nombre,
        String ubicacion
) {

    public static LaboratorioResponse from(Laboratorio laboratorio) {

        return new LaboratorioResponse(
                laboratorio.getId(),
                laboratorio.getCodigo(),
                laboratorio.getNombre(),
                laboratorio.getUbicacion()
        );
    }
}