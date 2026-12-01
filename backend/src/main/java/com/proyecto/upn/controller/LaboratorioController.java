package com.proyecto.upn.controller;

import com.proyecto.upn.dto.LaboratorioRequest;
import com.proyecto.upn.dto.LaboratorioResponse;
import com.proyecto.upn.entity.Laboratorio;
import com.proyecto.upn.service.LaboratorioService;

import jakarta.validation.Valid;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/laboratorios")
public class LaboratorioController {

    private final LaboratorioService service;

    public LaboratorioController(LaboratorioService service) {
        this.service = service;
    }

    // GET /api/laboratorios
    @GetMapping
    public ResponseEntity<List<LaboratorioResponse>> index() {

        List<LaboratorioResponse> laboratorios = service.listar()
                .stream()
                .map(LaboratorioResponse::from)
                .toList();

        return ResponseEntity.ok(laboratorios);
    }

    // GET /api/laboratorios/{id}
    @GetMapping("/{id}")
    public ResponseEntity<LaboratorioResponse> show(
            @PathVariable("id") Long id) {

        Laboratorio laboratorio = service.buscarPorId(id);

        return ResponseEntity.ok(
                LaboratorioResponse.from(laboratorio)
        );
    }

    // POST /api/laboratorios
    @PostMapping
    public ResponseEntity<LaboratorioResponse> create(
            @Valid @RequestBody LaboratorioRequest request) {

        Laboratorio laboratorio = service.registrar(
                request.codigo(),
                request.nombre(),
                request.ubicacion()
        );

        LaboratorioResponse respuesta =
                LaboratorioResponse.from(laboratorio);

        URI location = URI.create(
                "/api/laboratorios/" + respuesta.id()
        );

        return ResponseEntity.created(location).body(respuesta);
    }

    // PUT /api/laboratorios/{id}
    @PutMapping("/{id}")
    public ResponseEntity<LaboratorioResponse> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody LaboratorioRequest request) {

        Laboratorio laboratorio = service.actualizar(
                id,
                request.codigo(),
                request.nombre(),
                request.ubicacion()
        );

        return ResponseEntity.ok(
                LaboratorioResponse.from(laboratorio)
        );
    }

    // DELETE /api/laboratorios/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") Long id) {

        service.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}