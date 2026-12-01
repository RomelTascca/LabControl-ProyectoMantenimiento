package com.proyecto.upn;

import com.proyecto.upn.service.EquipoService;
import com.proyecto.upn.entity.*;
import com.proyecto.upn.repository.*;
import com.proyecto.upn.exception.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Pruebas unitarias puras: sin Spring, conexión JDBC ni contexto de seguridad. */
class EquipoServiceUnitTest {
    private EquipoRepository equipos;
    private LaboratorioRepository laboratorios;
    private SolicitudMantenimientoRepository solicitudes;
    private EquipoService service;
    @BeforeEach void preparar() {
        equipos = mock(EquipoRepository.class);
        laboratorios = mock(LaboratorioRepository.class);
        solicitudes = mock(SolicitudMantenimientoRepository.class);
        service = new EquipoService(equipos, laboratorios, solicitudes);
    }
    @Test void parametrosDePaginaInvalidosNoConsultanLaBase() {
        assertThrows(IllegalArgumentException.class, () -> service.paginar(-1, 10, null, null, ""));
        assertThrows(IllegalArgumentException.class, () -> service.paginar(0, 101, null, null, ""));
        verifyNoInteractions(equipos, laboratorios);
    }
    @Test void codigoDuplicadoNoGuardaOtroEquipo() {
        when(equipos.existsByCodigoPatrimonial("EQ-1")).thenReturn(true);
        assertThrows(ConflictoException.class,
                () -> service.registrar(" EQ-1 ", "Monitor", null, null, EstadoEquipo.OPERATIVO, 1L));
        verify(equipos, never()).save(any());
        verifyNoInteractions(laboratorios);
    }
    @Test void laboratorioInexistenteImpideRegistro() {
        when(laboratorios.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class,
                () -> service.registrar("EQ-1", "Monitor", null, null, EstadoEquipo.OPERATIVO, 99L));
        verify(equipos, never()).save(any());
    }
    @Test void equipoConSolicitudesNoSeElimina() {
        Equipo equipo = new Equipo(); equipo.setId(1L);
        when(equipos.findById(1L)).thenReturn(Optional.of(equipo));
        when(solicitudes.existsByEquipo_Id(1L)).thenReturn(true);
        assertThrows(ConflictoException.class, () -> service.eliminar(1L));
        verify(equipos, never()).delete(any());
    }
    @Test void registroNormalizaCamposYAsociaLaboratorio() {
        Laboratorio lab = new Laboratorio(); lab.setId(7L);
        when(laboratorios.findById(7L)).thenReturn(Optional.of(lab));
        when(equipos.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
        Equipo resultado = service.registrar(" EQ-1 ", " Monitor ", "  ", " Modelo ", EstadoEquipo.OPERATIVO, 7L);
        assertEquals("EQ-1", resultado.getCodigoPatrimonial());
        assertEquals("Monitor", resultado.getNombre());
        assertNull(resultado.getMarca());
        assertEquals("Modelo", resultado.getModelo());
        assertSame(lab, resultado.getLaboratorio());
    }
    @Test void resumenTransformaProyeccionNativaSinCargarEntidades() {
        ResumenEquipoProjection fila = mock(ResumenEquipoProjection.class);
        when(fila.getEstado()).thenReturn("OPERATIVO"); when(fila.getTotal()).thenReturn(4L);
        when(equipos.resumirPorEstado(null)).thenReturn(List.of(fila));
        var respuesta = service.resumenPorEstado(null);
        assertEquals(4, respuesta.get(0).total());
        assertEquals("OPERATIVO", respuesta.get(0).estado());
        verify(equipos, never()).findAll();
    }
}
