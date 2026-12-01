package com.proyecto.upn.controller;

import java.util.List;

import com.proyecto.upn.dto.RegistroUsuarioRequest;
import com.proyecto.upn.dto.RegistroUsuarioResponse;
import com.proyecto.upn.dto.TecnicoResponse;
import com.proyecto.upn.entity.Usuario;
import com.proyecto.upn.exception.ConflictoException;
import com.proyecto.upn.repository.UsuarioRepository;
import com.proyecto.upn.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioRepository repository;
    private final UsuarioService service;

    public UsuarioController(
            UsuarioRepository repository,
            UsuarioService service) {

        this.repository = repository;
        this.service = service;
    }

    @io.swagger.v3.oas.annotations.security.SecurityRequirements
    @PostMapping("/registro")
    public ResponseEntity<RegistroUsuarioResponse> registrar(
            @Valid @RequestBody RegistroUsuarioRequest request) {

        if (repository.existsByUsername(request.username())) {
            throw new ConflictoException(
                    "El nombre de usuario ya está registrado");
        }

        if (repository.existsByEmail(request.email())) {
            throw new ConflictoException(
                    "El correo electrónico ya está registrado");
        }

        // La sobrecarga de cuatro parámetros asigna RESPONSABLE.
        // El cliente no puede seleccionar un rol privilegiado.
        Usuario usuario = service.registrar(
                request.nombre(),
                request.username(),
                request.email(),
                request.password());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(RegistroUsuarioResponse.from(usuario));
    }

    @GetMapping("/tecnicos")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TecnicoResponse>> listarTecnicos() {

        List<TecnicoResponse> tecnicos = repository
                .findByRolAndActivoTrueOrderByNombreAsc("TECNICO")
                .stream()
                .map(TecnicoResponse::from)
                .toList();

        return ResponseEntity.ok(tecnicos);
    }
}