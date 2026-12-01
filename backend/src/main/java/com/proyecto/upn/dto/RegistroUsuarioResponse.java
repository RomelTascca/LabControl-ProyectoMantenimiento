package com.proyecto.upn.dto;

import com.proyecto.upn.entity.Usuario;

public record RegistroUsuarioResponse(
        Long id,
        String nombre,
        String username,
        String email,
        String rol,
        Boolean activo
) {

    public static RegistroUsuarioResponse from(Usuario usuario) {

        return new RegistroUsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getUsername(),
                usuario.getEmail(),
                usuario.getRol(),
                usuario.getActivo());
    }
}