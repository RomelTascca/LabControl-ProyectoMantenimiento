package com.proyecto.upn.repository;

import com.proyecto.upn.entity.SolicitudMantenimiento;
import com.proyecto.upn.entity.EstadoSolicitud;
import com.proyecto.upn.entity.Prioridad;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SolicitudMantenimientoRepository
        extends JpaRepository<SolicitudMantenimiento, Long> {

    @Override
    @EntityGraph(attributePaths = {"equipo", "solicitante", "tecnico"})
    List<SolicitudMantenimiento> findAll();

    @Override
    @EntityGraph(attributePaths = {"equipo", "solicitante", "tecnico"})
    Optional<SolicitudMantenimiento> findById(Long id);

    @EntityGraph(attributePaths = {"equipo", "solicitante", "tecnico"})
    List<SolicitudMantenimiento> findByEstado(EstadoSolicitud estado);

    List<SolicitudMantenimiento> findByPrioridad(Prioridad prioridad);

    List<SolicitudMantenimiento>
            findByEquipo_IdOrderByFechaRegistroDesc(Long equipoId);

    List<SolicitudMantenimiento>
            findByEquipo_Laboratorio_Id(Long laboratorioId);

    @EntityGraph(attributePaths = {"equipo", "solicitante", "tecnico"})
    List<SolicitudMantenimiento> findBySolicitante_Id(Long solicitanteId);

    @EntityGraph(attributePaths = {"equipo", "solicitante", "tecnico"})
    List<SolicitudMantenimiento> findByTecnico_Id(Long tecnicoId);

    boolean existsByEquipo_Id(Long equipoId);

    boolean existsBySolicitante_IdOrTecnico_Id(
            Long solicitanteId, Long tecnicoId);

    @EntityGraph(attributePaths = {"equipo", "solicitante", "tecnico"})
    // JPQL definida directamente en el repositorio.
    @Query(
            "SELECT s FROM SolicitudMantenimiento s "
            + "WHERE s.estado = :estado "
            + "AND s.equipo.laboratorio.id = :laboratorioId "
            + "ORDER BY s.fechaRegistro DESC, s.id DESC"
    )
    List<SolicitudMantenimiento> buscarPorEstadoYLaboratorio(
            @Param("estado") EstadoSolicitud estado,
            @Param("laboratorioId") Long laboratorioId);

    @EntityGraph(attributePaths = {"equipo", "solicitante", "tecnico"})
    // Invoca la Named Query definida en la entidad.
    @Query(name = "SolicitudMantenimiento.historialPorEquipo")
    List<SolicitudMantenimiento> consultarHistorialPorEquipo(
            @Param("equipoId") Long equipoId);
}