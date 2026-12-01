package com.proyecto.upn;

import com.proyecto.upn.entity.*;
import com.proyecto.upn.service.*;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RegistroMantenimientoDemoTest {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private LaboratorioService laboratorioService;

    @Autowired
    private EquipoService equipoService;

    @Autowired
    private SolicitudMantenimientoService solicitudService;

    @AfterEach
    void limpiarAutenticacion() {
        SecurityContextHolder.clearContext();
    }

    private void autenticar(Usuario usuario) {

        var principal = User.withUsername(usuario.getUsername())
                .password(usuario.getPasswordHash())
                .roles(usuario.getRol())
                .build();

        var authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                        principal,
                        null,
                        principal.getAuthorities());

        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);
    }

    @Test
    void registrarDemostracion() {

        String codigo = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12);

        Usuario responsable = usuarioService.registrar(
                "Santiago Lovón",
                "santiago_" + codigo,
                "santiago_" + codigo + "@example.com",
                "Clave12345",
                "RESPONSABLE");

        Usuario tecnico = usuarioService.registrar(
                "Ana Torres",
                "tecnico_" + codigo,
                "tecnico_" + codigo + "@example.com",
                "Clave12345",
                "TECNICO");

        Usuario administrador = usuarioService.registrar(
                "Administrador de demostración",
                "admin_demo_" + codigo,
                "admin_demo_" + codigo + "@example.com",
                "Clave12345",
                "ADMIN");

        autenticar(administrador);

        Laboratorio laboratorio = laboratorioService.registrar(
                "LAB-" + codigo,
                "Laboratorio de informática",
                "Pabellón A, segundo piso");

        Equipo equipo = equipoService.registrar(
                "EQ-" + codigo,
                "Computadora de escritorio",
                "Lenovo",
                "ThinkCentre",
                EstadoEquipo.AVERIADO,
                laboratorio.getId());

        // El responsable registra su propia solicitud.
        autenticar(responsable);

        SolicitudMantenimiento solicitud = solicitudService.registrar(
                "La computadora no enciende",
                Prioridad.ALTA,
                equipo.getId(),
                responsable.getId());

        assertNotNull(solicitud.getId());

        assertEquals(
                EstadoSolicitud.PENDIENTE,
                solicitud.getEstado());

        assertEquals(
                responsable.getId(),
                solicitud.getSolicitante().getId());

        // El administrador asigna al técnico.
        autenticar(administrador);

        SolicitudMantenimiento asignada =
                solicitudService.asignarTecnico(
                        solicitud.getId(),
                        tecnico.getId());

        assertEquals(
                tecnico.getId(),
                asignada.getTecnico().getId());

        // El técnico asignado inicia la atención.
        autenticar(tecnico);

        solicitudService.cambiarEstado(
                solicitud.getId(),
                EstadoSolicitud.EN_PROCESO);

        SolicitudMantenimiento guardada =
                solicitudService.buscarPorId(solicitud.getId());

        assertEquals(
                EstadoSolicitud.EN_PROCESO,
                guardada.getEstado());

        // Consulta JPQL respetando los permisos del técnico.
        assertTrue(
                solicitudService.buscarPorEstadoYLaboratorio(
                        EstadoSolicitud.EN_PROCESO,
                        laboratorio.getId()
                ).stream().anyMatch(
                        s -> s.getId().equals(solicitud.getId())));

        // Named Query del historial del equipo.
        assertTrue(
                solicitudService.consultarHistorialPorEquipo(
                        equipo.getId()
                ).stream().anyMatch(
                        s -> s.getId().equals(solicitud.getId())));

        System.out.println("DEMOSTRACIÓN GUARDADA CORRECTAMENTE");
        System.out.println("Laboratorio ID: " + laboratorio.getId());
        System.out.println("Equipo ID: " + equipo.getId());
        System.out.println("Solicitud ID: " + solicitud.getId());
        System.out.println("Estado: " + guardada.getEstado());
    }
}