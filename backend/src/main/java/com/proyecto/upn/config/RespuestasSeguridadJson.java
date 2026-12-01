package com.proyecto.upn.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/**
 * Corrección Entrega 5: antes, las respuestas 401 y 403 llegaban con el
 * cuerpo vacío. Ahora usan el mismo formato JSON que ManejadorErrores
 * (fecha, status, error, mensaje), de modo que Angular y Postman reciben
 * un mensaje legible.
 */
@Component
public class RespuestasSeguridadJson
        implements AuthenticationEntryPoint, AccessDeniedHandler {

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException {

        response.setHeader("WWW-Authenticate", "Bearer");

        escribir(
                response,
                HttpStatus.UNAUTHORIZED,
                "Debes iniciar sesión con un token válido");
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException {

        escribir(
                response,
                HttpStatus.FORBIDDEN,
                "No tienes permiso para esta operación");
    }

    private void escribir(
            HttpServletResponse response,
            HttpStatus estado,
            String mensaje) throws IOException {

        response.setStatus(estado.value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        String json = "{"
                + "\"fecha\":\"" + Instant.now() + "\","
                + "\"status\":" + estado.value() + ","
                + "\"error\":\"" + estado.getReasonPhrase() + "\","
                + "\"mensaje\":\"" + mensaje + "\""
                + "}";

        response.getWriter().write(json);
    }
}
