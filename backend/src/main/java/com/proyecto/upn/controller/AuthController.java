package com.proyecto.upn.controller;

import java.util.Map;

import com.proyecto.upn.dto.LoginRequest;
import com.proyecto.upn.dto.LoginResponse;
import com.proyecto.upn.entity.Usuario;
import com.proyecto.upn.repository.UsuarioRepository;
import com.proyecto.upn.service.JwtService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            UsuarioRepository usuarioRepository) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @io.swagger.v3.oas.annotations.security.SecurityRequirements
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request) {

        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            request.username(),
                            request.password()));

        } catch (AuthenticationException exception) {
            return credencialesIncorrectas();
        }

        Usuario usuario = usuarioRepository
                .findByUsername(authentication.getName())
                .orElse(null);

        if (usuario == null
                || !Boolean.TRUE.equals(usuario.getActivo())) {

            return credencialesIncorrectas();
        }

        String rol = usuario.getRol();

        boolean rolCoincide = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_" + rol));

        if (!rolCoincide) {
            return credencialesIncorrectas();
        }

        String token = jwtService.generarToken(authentication);

        LoginResponse response = new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpirationSeconds(),
                usuario.getId(),
                usuario.getUsername(),
                rol);

        return ResponseEntity.ok(response);
    }

    private ResponseEntity<?> credencialesIncorrectas() {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "status", 401,
                        "mensaje", "Credenciales incorrectas"));
    }
}