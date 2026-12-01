package com.proyecto.upn.service;

import com.proyecto.upn.entity.*;
import com.proyecto.upn.exception.ConflictoException;
import com.proyecto.upn.exception.RecursoNoEncontradoException;
import com.proyecto.upn.repository.EquipoRepository;
import com.proyecto.upn.repository.SolicitudMantenimientoRepository;
import com.proyecto.upn.repository.UsuarioRepository;

import java.util.List;
import java.util.Objects;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SolicitudMantenimientoService {

    private final SolicitudMantenimientoRepository solicitudRepository;
    private final EquipoRepository equipoRepository;
    private final UsuarioRepository usuarioRepository;

    public SolicitudMantenimientoService(
            SolicitudMantenimientoRepository solicitudRepository,
            EquipoRepository equipoRepository,
            UsuarioRepository usuarioRepository) {

        this.solicitudRepository = solicitudRepository;
        this.equipoRepository = equipoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public SolicitudMantenimiento registrar(
            String descripcion,
            Prioridad prioridad,
            Long equipoId,
            Long solicitanteId) {

        Usuario usuarioActual = obtenerUsuarioAutenticado();

        validarRegistro(solicitanteId, usuarioActual);
        validarDescripcion(descripcion);

        if (prioridad == null) {
            throw new IllegalArgumentException(
                    "La prioridad es obligatoria");
        }

        validarId(equipoId, "equipo");

        Equipo equipo = equipoRepository.findById(equipoId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el equipo con ID: " + equipoId));

        Usuario solicitante = obtenerUsuarioActivo(solicitanteId);

        SolicitudMantenimiento solicitud = new SolicitudMantenimiento();
        solicitud.setDescripcion(descripcion.trim());
        solicitud.setPrioridad(prioridad);
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);
        solicitud.setEquipo(equipo);
        solicitud.setSolicitante(solicitante);

        return solicitudRepository.save(solicitud);
    }

    @Transactional(readOnly = true)
    public List<SolicitudMantenimiento> listar() {

        Usuario usuarioActual = obtenerUsuarioAutenticado();

        return solicitudRepository.findAll()
                .stream()
                .filter(solicitud ->
                        puedeConsultar(solicitud, usuarioActual))
                .toList();
    }

    @Transactional(readOnly = true)
    public SolicitudMantenimiento buscarPorId(Long id) {

        Usuario usuarioActual = obtenerUsuarioAutenticado();
        SolicitudMantenimiento solicitud = obtenerSolicitud(id);

        validarConsulta(solicitud, usuarioActual);

        return solicitud;
    }

    @Transactional
    public SolicitudMantenimiento actualizar(
            Long id,
            String descripcion,
            Prioridad prioridad) {

        Usuario usuarioActual = obtenerUsuarioAutenticado();
        SolicitudMantenimiento solicitud = obtenerSolicitud(id);

        validarEdicion(solicitud, usuarioActual);
        validarDescripcion(descripcion);

        if (prioridad == null) {
            throw new IllegalArgumentException(
                    "La prioridad es obligatoria");
        }

        if (solicitud.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new ConflictoException(
                    "Solo se pueden editar solicitudes pendientes");
        }

        solicitud.setDescripcion(descripcion.trim());
        solicitud.setPrioridad(prioridad);

        return solicitudRepository.save(solicitud);
    }

    @Transactional
    public SolicitudMantenimiento asignarTecnico(
            Long solicitudId,
            Long tecnicoId) {

        Usuario usuarioActual = obtenerUsuarioAutenticado();

        if (!"ADMIN".equals(usuarioActual.getRol())) {
            throw new AccessDeniedException(
                    "Solo el administrador puede asignar técnicos");
        }

        SolicitudMantenimiento solicitud =
                obtenerSolicitud(solicitudId);

        if (solicitud.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new ConflictoException(
                    "Solo se puede asignar un técnico "
                    + "a una solicitud pendiente");
        }

        Usuario tecnico = obtenerUsuarioActivo(tecnicoId);

        if (!"TECNICO".equals(tecnico.getRol())) {
            throw new IllegalArgumentException(
                    "El usuario seleccionado debe tener el rol TECNICO");
        }

        solicitud.setTecnico(tecnico);

        return solicitudRepository.save(solicitud);
    }

    @Transactional
    public SolicitudMantenimiento cambiarEstado(
            Long id,
            EstadoSolicitud nuevoEstado) {

        Usuario usuarioActual = obtenerUsuarioAutenticado();
        SolicitudMantenimiento solicitud = obtenerSolicitud(id);

        validarAtencion(solicitud, usuarioActual);

        if (nuevoEstado == null) {
            throw new IllegalArgumentException(
                    "El nuevo estado es obligatorio");
        }

        EstadoSolicitud estadoActual = solicitud.getEstado();

        boolean transicionValida =
                (estadoActual == EstadoSolicitud.PENDIENTE
                        && nuevoEstado == EstadoSolicitud.EN_PROCESO)
                || (estadoActual == EstadoSolicitud.EN_PROCESO
                        && nuevoEstado == EstadoSolicitud.FINALIZADA);

        if (!transicionValida) {
            throw new ConflictoException(
                    "Cambio de estado no permitido: "
                    + estadoActual + " -> " + nuevoEstado);
        }

        if (solicitud.getTecnico() == null) {
            throw new ConflictoException(
                    "La solicitud debe tener un técnico asignado");
        }

        // Verifica al técnico tanto al iniciar como al finalizar.
        Usuario tecnico = obtenerUsuarioActivo(
                solicitud.getTecnico().getId());

        if (!"TECNICO".equals(tecnico.getRol())) {
            throw new ConflictoException(
                    "El usuario asignado ya no tiene el rol TECNICO");
        }

        solicitud.setEstado(nuevoEstado);

        return solicitudRepository.save(solicitud);
    }

    @Transactional
    public void eliminar(Long id) {

        Usuario usuarioActual = obtenerUsuarioAutenticado();
        SolicitudMantenimiento solicitud = obtenerSolicitud(id);

        validarEdicion(solicitud, usuarioActual);

        if (solicitud.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new ConflictoException(
                    "Solo se pueden eliminar solicitudes pendientes");
        }

        solicitudRepository.delete(solicitud);
    }

    @Transactional(readOnly = true)
    public List<SolicitudMantenimiento> buscarPorEstadoYLaboratorio(
            EstadoSolicitud estado,
            Long laboratorioId) {

        Usuario usuarioActual = obtenerUsuarioAutenticado();

        if (estado == null) {
            throw new IllegalArgumentException(
                    "El estado es obligatorio");
        }

        validarId(laboratorioId, "laboratorio");

        return solicitudRepository
                .buscarPorEstadoYLaboratorio(estado, laboratorioId)
                .stream()
                .filter(solicitud ->
                        puedeConsultar(solicitud, usuarioActual))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SolicitudMantenimiento> consultarHistorialPorEquipo(
            Long equipoId) {

        Usuario usuarioActual = obtenerUsuarioAutenticado();

        validarId(equipoId, "equipo");

        if (!equipoRepository.existsById(equipoId)) {
            throw new RecursoNoEncontradoException(
                    "No existe el equipo con ID: " + equipoId);
        }

        return solicitudRepository
                .consultarHistorialPorEquipo(equipoId)
                .stream()
                .filter(solicitud ->
                        puedeConsultar(solicitud, usuarioActual))
                .toList();
    }

    private Usuario obtenerUsuarioAutenticado() {

        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new AccessDeniedException(
                    "Debes iniciar sesión");
        }

        Usuario usuario = usuarioRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() -> new AccessDeniedException(
                        "El usuario autenticado ya no existe"));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new AccessDeniedException(
                    "La cuenta está desactivada");
        }

        String rol = usuario.getRol();

        if (!"ADMIN".equals(rol)
                && !"RESPONSABLE".equals(rol)
                && !"TECNICO".equals(rol)) {

            throw new AccessDeniedException(
                    "El usuario no tiene un rol permitido");
        }

        boolean rolCoincide = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_" + rol));

        if (!rolCoincide) {
            throw new AccessDeniedException(
                    "Tus permisos cambiaron. Inicia sesión nuevamente");
        }

        return usuario;
    }

    private boolean puedeConsultar(
            SolicitudMantenimiento solicitud,
            Usuario usuario) {

        return switch (usuario.getRol()) {

            case "ADMIN" -> true;

            case "RESPONSABLE" -> Objects.equals(
                    solicitud.getSolicitante().getId(),
                    usuario.getId());

            case "TECNICO" -> solicitud.getTecnico() != null
                    && Objects.equals(
                            solicitud.getTecnico().getId(),
                            usuario.getId());

            default -> false;
        };
    }

    private void validarConsulta(
            SolicitudMantenimiento solicitud,
            Usuario usuario) {

        if (!puedeConsultar(solicitud, usuario)) {
            throw new AccessDeniedException(
                    "No tienes permiso para consultar esta solicitud");
        }
    }

    private void validarEdicion(
            SolicitudMantenimiento solicitud,
            Usuario usuario) {

        if ("ADMIN".equals(usuario.getRol())) {
            return;
        }

        boolean esPropietario =
                "RESPONSABLE".equals(usuario.getRol())
                && Objects.equals(
                        solicitud.getSolicitante().getId(),
                        usuario.getId());

        if (!esPropietario) {
            throw new AccessDeniedException(
                    "Solo puedes modificar o eliminar "
                    + "tus propias solicitudes");
        }
    }

    private void validarAtencion(
            SolicitudMantenimiento solicitud,
            Usuario usuario) {

        if ("ADMIN".equals(usuario.getRol())) {
            return;
        }

        boolean esTecnicoAsignado =
                "TECNICO".equals(usuario.getRol())
                && solicitud.getTecnico() != null
                && Objects.equals(
                        solicitud.getTecnico().getId(),
                        usuario.getId());

        if (!esTecnicoAsignado) {
            throw new AccessDeniedException(
                    "Solo puedes atender solicitudes asignadas a ti");
        }
    }

    private void validarRegistro(
            Long solicitanteId,
            Usuario usuario) {

        if ("ADMIN".equals(usuario.getRol())) {
            return;
        }

        boolean puedeRegistrar =
                "RESPONSABLE".equals(usuario.getRol())
                && Objects.equals(solicitanteId, usuario.getId());

        if (!puedeRegistrar) {
            throw new AccessDeniedException(
                    "No puedes registrar solicitudes "
                    + "a nombre de otro usuario");
        }
    }

    private SolicitudMantenimiento obtenerSolicitud(Long id) {

        validarId(id, "solicitud");

        return solicitudRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una solicitud con ID: " + id));
    }

    private Usuario obtenerUsuarioActivo(Long id) {

        validarId(id, "usuario");

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un usuario con ID: " + id));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalArgumentException(
                    "El usuario está desactivado");
        }

        return usuario;
    }

    private void validarId(Long id, String entidad) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El ID de " + entidad + " debe ser positivo");
        }
    }

    private void validarDescripcion(String descripcion) {

        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException(
                    "La descripción es obligatoria");
        }

        if (descripcion.trim().length() > 1000) {
            throw new IllegalArgumentException(
                    "La descripción admite máximo 1000 caracteres");
        }
    }
}