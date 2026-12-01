package com.proyecto.upn;

import com.proyecto.upn.entity.Usuario;
import com.proyecto.upn.repository.UsuarioRepository;
import com.proyecto.upn.service.UsuarioService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PrepararUsuariosSolicitudTest {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void prepararUsuarios() {

        Usuario responsable = usuarioRepository
                .findByUsername("responsable_solicitudes")
                .orElseGet(() -> usuarioService.registrar(
                        "Santiago Lovón",
                        "responsable_solicitudes",
                        "responsable.solicitudes@example.com",
                        "PruebaLab2026!",
                        "RESPONSABLE"
                ));

        Usuario tecnico = usuarioRepository
                .findByUsername("tecnico_solicitudes")
                .orElseGet(() -> usuarioService.registrar(
                        "Técnico de prueba",
                        "tecnico_solicitudes",
                        "tecnico.solicitudes@example.com",
                        "PruebaLab2026!",
                        "TECNICO"
                ));

        assertEquals("RESPONSABLE", responsable.getRol());
        assertTrue(Boolean.TRUE.equals(responsable.getActivo()));

        assertEquals("TECNICO", tecnico.getRol());
        assertTrue(Boolean.TRUE.equals(tecnico.getActivo()));

        System.out.println("RESPONSABLE ID: " + responsable.getId());
        System.out.println("TECNICO ID: " + tecnico.getId());
    }
}