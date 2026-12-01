package com.proyecto.upn;

import com.proyecto.upn.entity.Usuario;
import com.proyecto.upn.repository.UsuarioRepository;
import com.proyecto.upn.service.UsuarioService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PrepararAdministradorTest {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void prepararAdministrador() {

        Usuario administrador = usuarioRepository
                .findByUsername("admin_mantenimiento")
                .orElseGet(() -> usuarioService.registrar(
                        "Administrador de mantenimiento",
                        "admin_mantenimiento",
                        "admin.mantenimiento@example.com",
                        "AdminLab2026!",
                        "ADMIN"));

        assertEquals("ADMIN", administrador.getRol());
        assertTrue(Boolean.TRUE.equals(
                administrador.getActivo()));

        System.out.println(
                "ADMIN ID: " + administrador.getId());
    }
}