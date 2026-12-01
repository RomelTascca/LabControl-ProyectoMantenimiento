package com.proyecto.upn.controller;

import com.proyecto.upn.dto.EquipoRequest;
import com.proyecto.upn.dto.PaginaResponse;
import com.proyecto.upn.dto.EquiposLoteRequest;
import com.proyecto.upn.entity.EstadoEquipo;
import com.proyecto.upn.dto.EquipoResponse;
import com.proyecto.upn.entity.Equipo;
import com.proyecto.upn.service.EquipoService;

import jakarta.validation.Valid;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/equipos")
public class EquipoController {

    private final EquipoService service;

    public EquipoController(EquipoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<EquipoResponse>> index() {

        List<EquipoResponse> equipos = service.listar()
                .stream()
                .map(EquipoResponse::from)
                .toList();

        return ResponseEntity.ok(equipos);
    }

    @io.swagger.v3.oas.annotations.Operation(summary = "Consultar equipos paginados",
            description = "Página base cero; size entre 1 y 100. Orden estable por ID ascendente. "
                    + "Filtros opcionales de laboratorio, estado y búsqueda literal por nombre/código.")
    @GetMapping("/pagina")
    public PaginaResponse<EquipoResponse> pagina(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "laboratorioId", required = false) Long laboratorioId,
            @RequestParam(name = "estado", required = false) EstadoEquipo estado,
            @RequestParam(name = "busqueda", defaultValue = "") String busqueda) {
        return service.paginar(page, size, laboratorioId, estado, busqueda);
    }

    @io.swagger.v3.oas.annotations.Operation(summary = "Registrar lote atómico de equipos",
            description = "Sólo ADMIN. Entre 1 y 100 equipos. Si uno falla, ninguno se guarda.")
    @PostMapping("/lote")
    public ResponseEntity<List<EquipoResponse>> lote(
            @Valid @RequestBody EquiposLoteRequest request) {
        return ResponseEntity.status(201).body(service.registrarLote(request.equipos()));
    }

    @io.swagger.v3.oas.annotations.Operation(summary = "Resumen de inventario mediante SQL nativo",
            description = "Conteos por estado del inventario completo o de un laboratorio. No se limita a la página actual.")
    @GetMapping("/resumen")
    public List<com.proyecto.upn.dto.ResumenEquipoResponse> resumen(
            @RequestParam(name = "laboratorioId", required = false) Long laboratorioId) {
        return service.resumenPorEstado(laboratorioId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipoResponse> show(
            @PathVariable("id") Long id) {

        Equipo equipo = service.buscarPorId(id);

        return ResponseEntity.ok(EquipoResponse.from(equipo));
    }

    @GetMapping("/laboratorio/{laboratorioId}")
    public ResponseEntity<List<EquipoResponse>> porLaboratorio(
            @PathVariable("laboratorioId") Long laboratorioId) {

        List<EquipoResponse> equipos =
                service.listarPorLaboratorio(laboratorioId)
                        .stream()
                        .map(EquipoResponse::from)
                        .toList();

        return ResponseEntity.ok(equipos);
    }

    @PostMapping
    public ResponseEntity<EquipoResponse> create(
            @Valid @RequestBody EquipoRequest request) {

        Equipo equipo = service.registrar(
                request.codigoPatrimonial(),
                request.nombre(),
                request.marca(),
                request.modelo(),
                request.estado(),
                request.laboratorioId()
        );

        EquipoResponse respuesta = EquipoResponse.from(equipo);

        URI location = URI.create(
                "/api/equipos/" + respuesta.id()
        );

        return ResponseEntity.created(location).body(respuesta);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipoResponse> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody EquipoRequest request) {

        Equipo equipo = service.actualizar(
                id,
                request.codigoPatrimonial(),
                request.nombre(),
                request.marca(),
                request.modelo(),
                request.estado(),
                request.laboratorioId()
        );

        return ResponseEntity.ok(EquipoResponse.from(equipo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") Long id) {

        service.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}