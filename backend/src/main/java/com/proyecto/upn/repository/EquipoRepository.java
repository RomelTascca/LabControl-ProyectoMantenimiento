package com.proyecto.upn.repository;

import com.proyecto.upn.entity.Equipo;
import com.proyecto.upn.entity.EstadoEquipo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EquipoRepository
        extends JpaRepository<Equipo, Long> {

    // JOIN FETCH de relación to-one: evita consultas adicionales por laboratorio.
    @EntityGraph(attributePaths = "laboratorio")
    @Query(value = "SELECT e FROM Equipo e WHERE "
            + "(:laboratorioId IS NULL OR e.laboratorio.id = :laboratorioId) "
            + "AND (:estado IS NULL OR e.estado = :estado) "
            + "AND (LOWER(e.nombre) LIKE LOWER(:patron) ESCAPE '!' "
            + "OR LOWER(e.codigoPatrimonial) LIKE LOWER(:patron) ESCAPE '!')",
            countQuery = "SELECT COUNT(e) FROM Equipo e WHERE "
            + "(:laboratorioId IS NULL OR e.laboratorio.id = :laboratorioId) "
            + "AND (:estado IS NULL OR e.estado = :estado) "
            + "AND (LOWER(e.nombre) LIKE LOWER(:patron) ESCAPE '!' "
            + "OR LOWER(e.codigoPatrimonial) LIKE LOWER(:patron) ESCAPE '!')")
    Page<Equipo> buscarPagina(@Param("laboratorioId") Long laboratorioId,
            @Param("estado") EstadoEquipo estado, @Param("patron") String patron,
            Pageable pageable);

    // SQL NATIVO: usa nombres físicos de tabla y columna, no nombres de entidades.
    @Query(value = "SELECT e.estado AS estado, COUNT(*) AS total FROM equipo e "
            + "WHERE (:laboratorioId IS NULL OR e.laboratorio_id = :laboratorioId) "
            + "GROUP BY e.estado ORDER BY e.estado", nativeQuery = true)
    List<ResumenEquipoProjection> resumirPorEstado(@Param("laboratorioId") Long laboratorioId);

    Optional<Equipo> findByCodigoPatrimonial(String codigoPatrimonial);

    boolean existsByCodigoPatrimonial(String codigoPatrimonial);

    List<Equipo> findByLaboratorio_Id(Long laboratorioId);

    boolean existsByLaboratorio_Id(Long laboratorioId);

    List<Equipo> findByEstado(EstadoEquipo estado);
}