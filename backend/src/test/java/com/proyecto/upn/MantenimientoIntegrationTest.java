package com.proyecto.upn;

import com.proyecto.upn.entity.*;
import com.proyecto.upn.exception.ConflictoException;
import com.proyecto.upn.exception.RecursoNoEncontradoException;
import com.proyecto.upn.service.*;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class MantenimientoIntegrationTest {

    @Autowired
    private LaboratorioService laboratorioService;

    @Autowired
    private EquipoService equipoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private SolicitudMantenimientoService solicitudService;

    @AfterEach
    void limpiarAutenticacion() {
        SecurityContextHolder.clearContext();
    }

    private String codigoUnico() {
        return UUID.randomUUID().toString()
                .replace("-", "")
                .substring(0, 12);
    }

    /*
     * Simula una autenticación para probar las reglas del servicio.
     * No sustituye la prueba HTTP del login y del token JWT.
     */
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

    private Usuario crearUsuario(String rol) {

        String codigo = codigoUnico();
        String username = rol.toLowerCase(java.util.Locale.ROOT)
                + "_" + codigo;

        return usuarioService.registrar(
                "Usuario de prueba " + rol,
                username,
                username + "@example.com",
                "ClavePrueba2026!",
                rol);
    }

    private Laboratorio crearLaboratorio() {

        return laboratorioService.registrar(
                "LAB-" + codigoUnico(),
                "Laboratorio de prueba",
                "Pabellón A");
    }

    private Equipo crearEquipo(Laboratorio laboratorio) {

        return equipoService.registrar(
                "EQ-" + codigoUnico(),
                "Computadora",
                "Lenovo",
                "ThinkCentre",
                EstadoEquipo.AVERIADO,
                laboratorio.getId());
    }

    @Test
    void probarCrudLaboratorioYEquipo() {

        Laboratorio laboratorio = crearLaboratorio();
        Equipo equipo = crearEquipo(laboratorio);

        assertNotNull(laboratorio.getId());
        assertNotNull(equipo.getId());

        assertEquals(
                "Laboratorio de prueba",
                laboratorioService.buscarPorId(
                        laboratorio.getId()).getNombre());

        assertEquals(
                laboratorio.getId(),
                equipoService.buscarPorId(
                        equipo.getId()).getLaboratorio().getId());

        List<Equipo> equipos = equipoService.listarPorLaboratorio(
                laboratorio.getId());

        assertEquals(1, equipos.size());
        assertEquals(equipo.getId(), equipos.get(0).getId());

        laboratorioService.actualizar(
                laboratorio.getId(),
                laboratorio.getCodigo(),
                "Laboratorio actualizado",
                "Pabellón B");

        equipoService.actualizar(
                equipo.getId(),
                equipo.getCodigoPatrimonial(),
                "Computadora actualizada",
                "Lenovo",
                "ThinkCentre",
                EstadoEquipo.OPERATIVO,
                laboratorio.getId());

        assertEquals(
                "Pabellón B",
                laboratorioService.buscarPorId(
                        laboratorio.getId()).getUbicacion());

        assertEquals(
                EstadoEquipo.OPERATIVO,
                equipoService.buscarPorId(
                        equipo.getId()).getEstado());

        equipoService.eliminar(equipo.getId());

        assertThrows(
                RecursoNoEncontradoException.class,
                () -> equipoService.buscarPorId(equipo.getId()));

        laboratorioService.eliminar(laboratorio.getId());

        assertThrows(
                RecursoNoEncontradoException.class,
                () -> laboratorioService.buscarPorId(
                        laboratorio.getId()));
    }

    @Test
    void probarFlujoMantenimientoYConsultas() {

        Usuario responsable = crearUsuario("RESPONSABLE");
        Usuario administrador = crearUsuario("ADMIN");
        Usuario tecnico = crearUsuario("TECNICO");

        Laboratorio laboratorio = crearLaboratorio();
        Laboratorio otroLaboratorio = crearLaboratorio();
        Equipo equipo = crearEquipo(laboratorio);

        autenticar(responsable);

        SolicitudMantenimiento solicitud = solicitudService.registrar(
                "La computadora no enciende",
                Prioridad.ALTA,
                equipo.getId(),
                responsable.getId());

        Long id = solicitud.getId();

        assertNotNull(id);
        assertNotNull(solicitud.getFechaRegistro());
        assertEquals(EstadoSolicitud.PENDIENTE, solicitud.getEstado());
        assertNull(solicitud.getTecnico());

        assertEquals(
                "La computadora no enciende",
                solicitudService.buscarPorId(id).getDescripcion());

        solicitudService.actualizar(
                id,
                "No enciende al presionar el botón",
                Prioridad.MEDIA);

        assertEquals(
                Prioridad.MEDIA,
                solicitudService.buscarPorId(id).getPrioridad());

        List<SolicitudMantenimiento> pendientes =
                solicitudService.buscarPorEstadoYLaboratorio(
                        EstadoSolicitud.PENDIENTE,
                        laboratorio.getId());

        assertEquals(1, pendientes.size());
        assertEquals(id, pendientes.get(0).getId());

        assertTrue(
                solicitudService.buscarPorEstadoYLaboratorio(
                        EstadoSolicitud.PENDIENTE,
                        otroLaboratorio.getId()).isEmpty());

        List<SolicitudMantenimiento> historial =
                solicitudService.consultarHistorialPorEquipo(
                        equipo.getId());

        assertEquals(1, historial.size());
        assertEquals(id, historial.get(0).getId());

        autenticar(administrador);

        solicitudService.asignarTecnico(id, tecnico.getId());

        assertEquals(
                tecnico.getId(),
                solicitudService.buscarPorId(id).getTecnico().getId());

        autenticar(tecnico);

        solicitudService.cambiarEstado(
                id, EstadoSolicitud.EN_PROCESO);

        assertEquals(
                EstadoSolicitud.EN_PROCESO,
                solicitudService.buscarPorId(id).getEstado());

        assertTrue(
                solicitudService.buscarPorEstadoYLaboratorio(
                        EstadoSolicitud.PENDIENTE,
                        laboratorio.getId()).isEmpty());

        solicitudService.cambiarEstado(
                id, EstadoSolicitud.FINALIZADA);

        assertEquals(
                EstadoSolicitud.FINALIZADA,
                solicitudService.buscarPorId(id).getEstado());

        autenticar(responsable);

        assertThrows(
                ConflictoException.class,
                () -> solicitudService.actualizar(
                        id, "Intento de edición", Prioridad.BAJA));

        assertThrows(
                ConflictoException.class,
                () -> solicitudService.eliminar(id));

        autenticar(administrador);

        assertThrows(
                ConflictoException.class,
                () -> solicitudService.cambiarEstado(
                        id, EstadoSolicitud.EN_PROCESO));
    }

    @Test
    void probarEliminacionSolicitudPendiente() {

        Usuario responsable = crearUsuario("RESPONSABLE");
        Laboratorio laboratorio = crearLaboratorio();
        Equipo equipo = crearEquipo(laboratorio);

        autenticar(responsable);

        SolicitudMantenimiento solicitud = solicitudService.registrar(
                "El equipo no muestra imagen",
                Prioridad.MEDIA,
                equipo.getId(),
                responsable.getId());

        Long id = solicitud.getId();

        solicitudService.eliminar(id);

        assertThrows(
                RecursoNoEncontradoException.class,
                () -> solicitudService.buscarPorId(id));

        equipoService.eliminar(equipo.getId());
        laboratorioService.eliminar(laboratorio.getId());
    }

    @Test
    void impedirAccesoASolicitudesAjenasYSuplantacion() {

        Usuario responsable = crearUsuario("RESPONSABLE");
        Usuario otroResponsable = crearUsuario("RESPONSABLE");
        Usuario administrador = crearUsuario("ADMIN");
        Usuario tecnico = crearUsuario("TECNICO");
        Usuario otroTecnico = crearUsuario("TECNICO");

        Laboratorio laboratorio = crearLaboratorio();
        Equipo equipo = crearEquipo(laboratorio);

        autenticar(responsable);

        SolicitudMantenimiento solicitud = solicitudService.registrar(
                "Falla de encendido",
                Prioridad.ALTA,
                equipo.getId(),
                responsable.getId());

        Long id = solicitud.getId();

        // Otro responsable no puede consultar, editar ni eliminar.
        autenticar(otroResponsable);

        assertTrue(solicitudService.listar().isEmpty());

        assertTrue(
                solicitudService.buscarPorEstadoYLaboratorio(
                        EstadoSolicitud.PENDIENTE,
                        laboratorio.getId()).isEmpty());

        assertTrue(
                solicitudService.consultarHistorialPorEquipo(
                        equipo.getId()).isEmpty());

        assertThrows(
                AccessDeniedException.class,
                () -> solicitudService.buscarPorId(id));

        assertThrows(
                AccessDeniedException.class,
                () -> solicitudService.actualizar(
                        id, "Edición ajena", Prioridad.BAJA));

        assertThrows(
                AccessDeniedException.class,
                () -> solicitudService.eliminar(id));

        // Tampoco puede registrar a nombre del primer responsable.
        assertThrows(
                AccessDeniedException.class,
                () -> solicitudService.registrar(
                        "Intento de suplantación",
                        Prioridad.MEDIA,
                        equipo.getId(),
                        responsable.getId()));

        autenticar(responsable);

        // El responsable no puede asignar técnicos.
        assertThrows(
                AccessDeniedException.class,
                () -> solicitudService.asignarTecnico(
                        id, tecnico.getId()));

        autenticar(administrador);

        solicitudService.asignarTecnico(id, tecnico.getId());

        // Un técnico diferente no puede consultar ni atender.
        autenticar(otroTecnico);

        assertTrue(solicitudService.listar().isEmpty());

        assertThrows(
                AccessDeniedException.class,
                () -> solicitudService.buscarPorId(id));

        assertThrows(
                AccessDeniedException.class,
                () -> solicitudService.cambiarEstado(
                        id, EstadoSolicitud.EN_PROCESO));

        // El técnico asignado sí puede iniciar la atención.
        autenticar(tecnico);

        assertTrue(
                solicitudService.listar().stream()
                        .anyMatch(item -> item.getId().equals(id)));

        solicitudService.cambiarEstado(
                id, EstadoSolicitud.EN_PROCESO);

        assertEquals(
                EstadoSolicitud.EN_PROCESO,
                solicitudService.buscarPorId(id).getEstado());
    }
}