package com.proyecto.upn;

import com.proyecto.upn.entity.Usuario;
import com.proyecto.upn.repository.UsuarioRepository;
import com.proyecto.upn.service.UsuarioService;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class RegistroUsuarioTest {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void probarRegistroUsuario() {

        // Generamos un username diferente en cada ejecución.
        String username = "santiago_"
                + UUID.randomUUID().toString().substring(0, 8);

        // Correo y contraseña de prueba.
        String email = username + "@example.com";

        Usuario usuario = usuarioService.registrar(
                "Santiago Lovón",
                username,
                email,
                "Clave12345"
        );

        // Comprobamos que la base de datos generó un ID.
        assertNotNull(usuario.getId());

        // Consultamos al usuario guardado.
        Usuario encontrado = usuarioRepository
                .findByUsername(username)
                .orElseThrow();

        // Verificamos los datos recuperados.
        assertEquals("Santiago Lovón", encontrado.getNombre());
        assertEquals(email, encontrado.getEmail());
        assertTrue(encontrado.getActivo());

        System.out.println("REGISTRO EXITOSO");
        System.out.println("ID: " + encontrado.getId());
        System.out.println("Nombre: " + encontrado.getNombre());
        System.out.println("Username: " + encontrado.getUsername());
        System.out.println("Email: " + encontrado.getEmail());
    }
}