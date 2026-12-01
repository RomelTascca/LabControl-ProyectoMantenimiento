package com.proyecto.upn.service;

import com.proyecto.upn.entity.Equipo;
import com.proyecto.upn.entity.EstadoEquipo;
import com.proyecto.upn.entity.Laboratorio;
import com.proyecto.upn.repository.EquipoRepository;
import com.proyecto.upn.repository.LaboratorioRepository;
import com.proyecto.upn.repository.SolicitudMantenimientoRepository;
import com.proyecto.upn.exception.ConflictoException;
import com.proyecto.upn.exception.RecursoNoEncontradoException;

import java.util.List;
import java.util.ArrayList;
import com.proyecto.upn.dto.EquipoRequest;
import com.proyecto.upn.dto.EquipoResponse;
import com.proyecto.upn.dto.PaginaResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EquipoService {

    private final EquipoRepository equipoRepository;
    private final LaboratorioRepository laboratorioRepository;
    private final SolicitudMantenimientoRepository solicitudRepository;

    public EquipoService(
            EquipoRepository equipoRepository,
            LaboratorioRepository laboratorioRepository,
            SolicitudMantenimientoRepository solicitudRepository) {

        this.equipoRepository = equipoRepository;
        this.laboratorioRepository = laboratorioRepository;
        this.solicitudRepository = solicitudRepository;
    }

    @Transactional
    public Equipo registrar(
            String codigoPatrimonial,
            String nombre,
            String marca,
            String modelo,
            EstadoEquipo estado,
            Long laboratorioId) {

        validarCampos(codigoPatrimonial, nombre, marca, modelo, estado);

        String codigoLimpio = codigoPatrimonial.trim();

        if (equipoRepository.existsByCodigoPatrimonial(codigoLimpio)) {
            throw new ConflictoException(
                    "El código patrimonial ya está registrado");
        }

        Laboratorio laboratorio = obtenerLaboratorio(laboratorioId);

        Equipo equipo = new Equipo();
        equipo.setCodigoPatrimonial(codigoLimpio);
        equipo.setNombre(nombre.trim());
        equipo.setMarca(limpiarOpcional(marca));
        equipo.setModelo(limpiarOpcional(modelo));
        equipo.setEstado(estado);
        equipo.setLaboratorio(laboratorio);

        return equipoRepository.save(equipo);
    }

    @Transactional(readOnly = true)
    public List<Equipo> listar() {
        return equipoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Equipo buscarPorId(Long id) {
        return obtenerEquipo(id);
    }

    @Transactional(readOnly = true)
    public List<Equipo> listarPorLaboratorio(Long laboratorioId) {

        obtenerLaboratorio(laboratorioId);

        return equipoRepository.findByLaboratorio_Id(laboratorioId);
    }

    @Transactional
    public Equipo actualizar(
            Long id,
            String codigoPatrimonial,
            String nombre,
            String marca,
            String modelo,
            EstadoEquipo estado,
            Long laboratorioId) {

        validarCampos(codigoPatrimonial, nombre, marca, modelo, estado);

        Equipo equipo = obtenerEquipo(id);
        String codigoLimpio = codigoPatrimonial.trim();

        equipoRepository.findByCodigoPatrimonial(codigoLimpio)
                .ifPresent(otro -> {
                    if (!otro.getId().equals(id)) {
                        throw new ConflictoException(
                                "El código patrimonial pertenece a otro equipo");
                    }
                });

        Laboratorio laboratorio = obtenerLaboratorio(laboratorioId);

        equipo.setCodigoPatrimonial(codigoLimpio);
        equipo.setNombre(nombre.trim());
        equipo.setMarca(limpiarOpcional(marca));
        equipo.setModelo(limpiarOpcional(modelo));
        equipo.setEstado(estado);
        equipo.setLaboratorio(laboratorio);

        return equipoRepository.save(equipo);
    }

    @Transactional
    public void eliminar(Long id) {

        Equipo equipo = obtenerEquipo(id);

        if (solicitudRepository.existsByEquipo_Id(id)) {
            throw new ConflictoException(
                    "No se puede eliminar un equipo con solicitudes asociadas");
        }

        equipoRepository.delete(equipo);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<EquipoResponse> paginar(int page, int size,
            Long laboratorioId, EstadoEquipo estado, String busqueda) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("page debe ser >= 0 y size entre 1 y 100");
        }
        if (laboratorioId != null) obtenerLaboratorio(laboratorioId);
        String texto = busqueda == null ? "" : busqueda.trim();
        if (texto.length() > 100) {
            throw new IllegalArgumentException("La búsqueda admite máximo 100 caracteres");
        }
        // Los comodines enviados por el usuario se buscan literalmente.
        String patron = "%" + texto.replace("!", "!!").replace("%", "!%")
                .replace("_", "!_") + "%";
        var pagina = equipoRepository.buscarPagina(laboratorioId, estado, patron,
                PageRequest.of(page, size, Sort.by("id").ascending()));
        // Conversión dentro de la transacción: no depende de Open Session in View.
        return PaginaResponse.from(pagina.map(EquipoResponse::from));
    }

    /** Una sola transacción: si falla cualquier registro se revierte todo el lote. */
    @Transactional
    public List<EquipoResponse> registrarLote(List<EquipoRequest> equipos) {
        if (equipos == null || equipos.isEmpty() || equipos.size() > 100) {
            throw new IllegalArgumentException("El lote debe contener entre 1 y 100 equipos");
        }
        List<EquipoResponse> respuestas = new ArrayList<>();
        for (EquipoRequest item : equipos) {
            if (item == null) throw new IllegalArgumentException("Equipo inválido en el lote");
            respuestas.add(EquipoResponse.from(registrar(item.codigoPatrimonial(),
                    item.nombre(), item.marca(), item.modelo(), item.estado(), item.laboratorioId())));
        }
        equipoRepository.flush();
        return respuestas;
    }

    @Transactional(readOnly = true)
    public List<com.proyecto.upn.dto.ResumenEquipoResponse> resumenPorEstado(Long laboratorioId) {
        if (laboratorioId != null) obtenerLaboratorio(laboratorioId);
        return equipoRepository.resumirPorEstado(laboratorioId).stream()
                .map(fila -> new com.proyecto.upn.dto.ResumenEquipoResponse(fila.getEstado(), fila.getTotal()))
                .toList();
    }

    private Equipo obtenerEquipo(Long id) {

        validarId(id, "equipo");

        return equipoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un equipo con ID: " + id));
    }

    private Laboratorio obtenerLaboratorio(Long id) {

        validarId(id, "laboratorio");

        return laboratorioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un laboratorio con ID: " + id));
    }

    private void validarId(Long id, String entidad) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El ID de " + entidad + " debe ser positivo");
        }
    }

    private void validarCampos(
            String codigoPatrimonial,
            String nombre,
            String marca,
            String modelo,
            EstadoEquipo estado) {

        if (codigoPatrimonial == null || codigoPatrimonial.isBlank()
                || nombre == null || nombre.isBlank()) {

            throw new IllegalArgumentException(
                    "El código patrimonial y el nombre son obligatorios");
        }

        if (estado == null) {
            throw new IllegalArgumentException(
                    "El estado del equipo es obligatorio");
        }

        if (codigoPatrimonial.trim().length() > 50
                || nombre.trim().length() > 100
                || (marca != null && marca.trim().length() > 80)
                || (modelo != null && modelo.trim().length() > 80)) {

            throw new IllegalArgumentException(
                    "Código: máximo 50 caracteres; nombre: 100; "
                    + "marca y modelo: 80");
        }
    }

    private String limpiarOpcional(String texto) {

        if (texto == null || texto.isBlank()) {
            return null;
        }

        return texto.trim();
    }
}