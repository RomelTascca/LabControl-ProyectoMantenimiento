package com.proyecto.upn.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroUsuarioRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(
                min = 3,
                max = 100,
                message = "El nombre debe tener entre 3 y 100 caracteres")
        String nombre,

        @NotBlank(message = "El usuario es obligatorio")
        @Size(
                min = 4,
                max = 50,
                message = "El usuario debe tener entre 4 y 50 caracteres")
        @Pattern(
                regexp = "^[a-zA-Z0-9._-]+$",
                message = "El usuario solo admite letras, números, puntos y guiones")
        String username,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo electrónico no es válido")
        @Size(
                max = 120,
                message = "El correo admite máximo 120 caracteres")
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(
                min = 8,
                message = "La contraseña debe tener al menos 8 caracteres")
        String password

) {

    public RegistroUsuarioRequest {
        nombre = nombre == null ? null : nombre.trim();
        username = username == null ? null : username.trim();
        email = email == null ? null : email.trim();
    }
}