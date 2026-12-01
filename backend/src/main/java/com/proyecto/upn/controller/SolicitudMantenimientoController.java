package com.proyecto.upn.controller;

import com.proyecto.upn.dto.*;
import com.proyecto.upn.entity.SolicitudMantenimiento;
import com.proyecto.upn.service.SolicitudMantenimientoService;

import jakarta.validation.Valid;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudMantenimientoController {

    private final SolicitudMantenimientoService service;

    public SolicitudMantenimientoController(
            SolicitudMantenimientoService service) {

        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<SolicitudResponse>> index() {

        List<SolicitudResponse> solicitudes = service.listar()
                .stream()
                .map(SolicitudResponse::from)
                .toList();

        return ResponseEntity.ok(solicitudes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SolicitudResponse> show(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                SolicitudResponse.from(service.buscarPorId(id))
        );
    }

    @PostMapping
    public ResponseEntity<SolicitudResponse> create(
            @Valid @RequestBody SolicitudRequest request) {

        SolicitudMantenimiento solicitud = service.registrar(
                request.descripcion(),
                request.prioridad(),
                request.equipoId(),
                request.solicitanteId()
        );

        SolicitudResponse respuesta = SolicitudResponse.from(solicitud);

        URI location = URI.create(
                "/api/solicitudes/" + respuesta.id()
        );

        return ResponseEntity.created(location).body(respuesta);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SolicitudResponse> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody SolicitudUpdateRequest request) {

        SolicitudMantenimiento solicitud = service.actualizar(
                id,
                request.descripcion(),
                request.prioridad()
        );

        return ResponseEntity.ok(SolicitudResponse.from(solicitud));
    }

    @PatchMapping("/{id}/tecnico")
    public ResponseEntity<SolicitudResponse> asignarTecnico(
            @PathVariable("id") Long id,
            @Valid @RequestBody AsignarTecnicoRequest request) {

        SolicitudMantenimiento solicitud = service.asignarTecnico(
                id,
                request.tecnicoId()
        );

        return ResponseEntity.ok(SolicitudResponse.from(solicitud));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<SolicitudResponse> cambiarEstado(
            @PathVariable("id") Long id,
            @Valid @RequestBody CambiarEstadoRequest request) {

        SolicitudMantenimiento solicitud = service.cambiarEstado(
                id,
                request.estado()
        );

        return ResponseEntity.ok(SolicitudResponse.from(solicitud));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") Long id) {

        service.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}