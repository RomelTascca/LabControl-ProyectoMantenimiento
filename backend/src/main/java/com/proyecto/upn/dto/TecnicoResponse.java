package com.proyecto.upn.dto;

import com.proyecto.upn.entity.Usuario;

public record TecnicoResponse(
        Long id,
        String nombre,
        String username
) {

    public static TecnicoResponse from(Usuario usuario) {

        return new TecnicoResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getUsername());
    }
}