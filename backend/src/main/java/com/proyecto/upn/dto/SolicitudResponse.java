package com.proyecto.upn.dto;

import com.proyecto.upn.entity.EstadoSolicitud;
import com.proyecto.upn.entity.Prioridad;
import com.proyecto.upn.entity.SolicitudMantenimiento;

import java.time.LocalDateTime;

public record SolicitudResponse(
        Long id,
        String descripcion,
        LocalDateTime fechaRegistro,
        Prioridad prioridad,
        EstadoSolicitud estado,
        Long equipoId,
        Long solicitanteId,
        Long tecnicoId
) {

    public static SolicitudResponse from(
            SolicitudMantenimiento solicitud) {

        Long tecnicoId = solicitud.getTecnico() == null
                ? null
                : solicitud.getTecnico().getId();

        return new SolicitudResponse(
                solicitud.getId(),
                solicitud.getDescripcion(),
                solicitud.getFechaRegistro(),
                solicitud.getPrioridad(),
                solicitud.getEstado(),
                solicitud.getEquipo().getId(),
                solicitud.getSolicitante().getId(),
                tecnicoId
        );
    }
}