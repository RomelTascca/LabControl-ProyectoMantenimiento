package com.proyecto.upn.service;

import com.proyecto.upn.entity.Laboratorio;
import com.proyecto.upn.repository.EquipoRepository;
import com.proyecto.upn.repository.LaboratorioRepository;
import com.proyecto.upn.exception.RecursoNoEncontradoException;
import com.proyecto.upn.exception.ConflictoException;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LaboratorioService {

    private final LaboratorioRepository laboratorioRepository;
    private final EquipoRepository equipoRepository;

    public LaboratorioService(
            LaboratorioRepository laboratorioRepository,
            EquipoRepository equipoRepository) {

        this.laboratorioRepository = laboratorioRepository;
        this.equipoRepository = equipoRepository;
    }

    @Transactional
    public Laboratorio registrar(
            String codigo,
            String nombre,
            String ubicacion) {

        validarCampos(codigo, nombre, ubicacion);

        codigo = codigo.trim();

        if (laboratorioRepository.existsByCodigo(codigo)) {
            throw new ConflictoException(
                    "El código del laboratorio ya está registrado");
        }

        Laboratorio laboratorio = new Laboratorio();
        laboratorio.setCodigo(codigo);
        laboratorio.setNombre(nombre.trim());
        laboratorio.setUbicacion(ubicacion.trim());

        return laboratorioRepository.save(laboratorio);
    }

    @Transactional(readOnly = true)
    public List<Laboratorio> listar() {
        return laboratorioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Laboratorio buscarPorId(Long id) {
        return obtenerLaboratorio(id);
    }

    @Transactional
    public Laboratorio actualizar(
            Long id,
            String codigo,
            String nombre,
            String ubicacion) {

        validarCampos(codigo, nombre, ubicacion);

        Laboratorio laboratorio = obtenerLaboratorio(id);
        String codigoLimpio = codigo.trim();

        laboratorioRepository.findByCodigo(codigoLimpio)
                .ifPresent(otro -> {
                    if (!otro.getId().equals(id)) {
                        throw new ConflictoException(
                                "El código pertenece a otro laboratorio");
                    }
                });

        laboratorio.setCodigo(codigoLimpio);
        laboratorio.setNombre(nombre.trim());
        laboratorio.setUbicacion(ubicacion.trim());

        return laboratorioRepository.save(laboratorio);
    }

    @Transactional
    public void eliminar(Long id) {

        Laboratorio laboratorio = obtenerLaboratorio(id);

        if (equipoRepository.existsByLaboratorio_Id(id)) {
            throw new ConflictoException(
                    "No se puede eliminar un laboratorio con equipos asociados");
        }

        laboratorioRepository.delete(laboratorio);
    }

    private Laboratorio obtenerLaboratorio(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El ID del laboratorio debe ser positivo");
        }

        return laboratorioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un laboratorio con ID: " + id));
    }

    private void validarCampos(
            String codigo,
            String nombre,
            String ubicacion) {

        if (codigo == null || codigo.isBlank()
                || nombre == null || nombre.isBlank()
                || ubicacion == null || ubicacion.isBlank()) {

            throw new IllegalArgumentException(
                    "Código, nombre y ubicación son obligatorios");
        }

        if (codigo.trim().length() > 30
                || nombre.trim().length() > 100
                || ubicacion.trim().length() > 150) {

            throw new IllegalArgumentException(
                    "Código: máximo 30 caracteres; nombre: 100; ubicación: 150");
        }
    }
}