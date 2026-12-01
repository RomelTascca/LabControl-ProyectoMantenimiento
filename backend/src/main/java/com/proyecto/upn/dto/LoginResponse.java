package com.proyecto.upn.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        Long usuarioId,
        String username,
        String rol
) {
}