package com.proyecto.upn.service;

import com.proyecto.upn.entity.Usuario;
import com.proyecto.upn.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository repository,
            PasswordEncoder passwordEncoder) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    // Mantiene la compatibilidad con la prueba anterior.
    public Usuario registrar(
            String nombre,
            String username,
            String email,
            String password) {

        return registrar(
                nombre,
                username,
                email,
                password,
                "RESPONSABLE"
        );
    }

    // Permite elegir el rol al registrar al usuario.
    public Usuario registrar(
            String nombre,
            String username,
            String email,
            String password,
            String rol) {

        validarCampos(nombre, username, email, password);

        String rolValidado = validarRol(rol);
        String usernameLimpio = username.trim();
        String emailLimpio = email.trim();

        if (repository.existsByUsername(usernameLimpio)) {
            throw new IllegalArgumentException(
                    "El nombre de usuario ya está registrado");
        }

        if (repository.existsByEmail(emailLimpio)) {
            throw new IllegalArgumentException(
                    "El correo electrónico ya está registrado");
        }

        Usuario usuario = new Usuario();

        usuario.setNombre(nombre.trim());
        usuario.setUsername(usernameLimpio);
        usuario.setEmail(emailLimpio);
        usuario.setPasswordHash(passwordEncoder.encode(password));
        usuario.setRol(rolValidado);
        usuario.setActivo(true);

        return repository.save(usuario);
    }

    private void validarCampos(
            String nombre,
            String username,
            String email,
            String password) {

        if (nombre == null || nombre.isBlank()
                || username == null || username.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()) {

            throw new IllegalArgumentException(
                    "Todos los campos son obligatorios");
        }

        if (nombre.trim().length() > 100
                || username.trim().length() > 50
                || email.trim().length() > 120) {

            throw new IllegalArgumentException(
                    "Nombre: máximo 100 caracteres; "
                    + "username: 50; email: 120");
        }

        // BCrypt admite contraseñas de hasta 72 bytes.
        if (password.getBytes(java.nio.charset.StandardCharsets.UTF_8)
                .length > 72) {

            throw new IllegalArgumentException(
                    "La contraseña admite máximo 72 bytes en UTF-8");
        }
    }

    private String validarRol(String rol) {

        if (rol == null || rol.isBlank()) {
            throw new IllegalArgumentException(
                    "El rol es obligatorio");
        }

        String rolNormalizado = rol.trim()
                .toUpperCase(java.util.Locale.ROOT);

        if (!"ADMIN".equals(rolNormalizado)
                && !"RESPONSABLE".equals(rolNormalizado)
                && !"TECNICO".equals(rolNormalizado)) {

            throw new IllegalArgumentException(
                    "El rol debe ser ADMIN, RESPONSABLE o TECNICO");
        }

        return rolNormalizado;
    }
}