package com.proyecto.upn;

import com.proyecto.upn.dto.EquipoRequest;
import com.proyecto.upn.entity.*;
import com.proyecto.upn.exception.ConflictoException;
import com.proyecto.upn.repository.EquipoRepository;
import com.proyecto.upn.service.EquipoService;
import com.proyecto.upn.service.LaboratorioService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import static org.junit.jupiter.api.Assertions.*;

/** Sin @Transactional en el test: comprueba COMMIT/ROLLBACK del servicio desde otra transacción. */
@SpringBootTest
class OptimizacionIntegrationTest {
    @Autowired EquipoService service;
    @Autowired EquipoRepository repository;
    @Autowired LaboratorioService laboratorios;
    @Autowired PlatformTransactionManager transactionManager;
    private Laboratorio lab;
    private String prefijo;

    @BeforeEach void preparar() {
        prefijo = UUID.randomUUID().toString().substring(0, 12);
        lab = laboratorios.registrar("OPT-" + prefijo, "Prueba optimización", "Local");
    }
    @AfterEach void limpiar() {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            repository.deleteAll(repository.findByLaboratorio_Id(lab.getId()));
            repository.flush();
            laboratorios.eliminar(lab.getId());
        });
    }
    private EquipoRequest datos(String sufijo, String nombre) {
        return new EquipoRequest("EQ-" + prefijo + sufijo, nombre, "Marca", "Modelo",
                EstadoEquipo.OPERATIVO, lab.getId());
    }
    @Test void paginasSinRepetidosYFiltrosEnBaseDeDatos() {
        service.registrarLote(List.of(datos("1", "Computadora"), datos("2", "Monitor"),
                datos("3", "Computadora 100%")));
        var primera = service.paginar(0, 2, lab.getId(), null, "");
        var segunda = service.paginar(1, 2, lab.getId(), null, "");
        assertEquals(3, primera.totalElements());
        assertEquals(2, primera.totalPages());
        assertEquals(2, primera.content().size());
        assertEquals(1, segunda.content().size());
        assertTrue(primera.content().stream().noneMatch(e -> e.id().equals(segunda.content().get(0).id())));
        assertTrue(segunda.last());
        assertEquals(2, service.paginar(0, 10, lab.getId(), null, "computadora").totalElements());
        assertEquals(1, service.paginar(0, 10, lab.getId(), null, "%").totalElements());
        assertEquals(0, service.paginar(0, 10, lab.getId(), EstadoEquipo.AVERIADO, "").totalElements());
        assertTrue(service.paginar(8, 2, lab.getId(), null, "").content().isEmpty());
    }
    @Test void rechazaPaginacionInvalida() {
        assertThrows(IllegalArgumentException.class, () -> service.paginar(-1, 10, null, null, ""));
        assertThrows(IllegalArgumentException.class, () -> service.paginar(0, 0, null, null, ""));
        assertThrows(IllegalArgumentException.class, () -> service.paginar(0, 101, null, null, ""));
    }
    @Test void loteExitosoConfirmaTodosLosRegistros() {
        var respuesta = service.registrarLote(List.of(datos("1", "Monitor"), datos("2", "Teclado")));
        assertEquals(2, respuesta.size());
        // Consulta posterior al retorno del servicio: su transacción ya terminó.
        assertEquals(2, repository.findByLaboratorio_Id(lab.getId()).size());
    }
    @Test void falloDelSegundoEquipoRevierteElPrimero() {
        var repetido = datos("1", "Monitor");
        assertThrows(ConflictoException.class,
                () -> service.registrarLote(List.of(repetido, repetido)));
        // La primera inserción usa IDENTITY y llegó a la BD, pero debe haberse revertido.
        assertFalse(repository.existsByCodigoPatrimonial(repetido.codigoPatrimonial()));
        assertTrue(repository.findByLaboratorio_Id(lab.getId()).isEmpty());
    }

    @Test void consultaNativaCuentaSoloElLaboratorioSolicitado() {
        service.registrarLote(List.of(datos("1", "Monitor"), datos("2", "Teclado")));
        var resumen = service.resumenPorEstado(lab.getId());
        assertEquals(1, resumen.size());
        assertEquals("OPERATIVO", resumen.get(0).estado());
        assertEquals(2L, resumen.get(0).total());
    }
}
