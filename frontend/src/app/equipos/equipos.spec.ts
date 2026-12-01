import { TestBed, ComponentFixture } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { describe, it, beforeEach, afterEach, expect } from 'vitest';
import { Equipos } from './equipos';
import { Equipo } from '../core/services/equipo.service';
import { AuthService } from '../core/services/auth.service';

describe('Equipos paginados', () => {
  let fixture: ComponentFixture<Equipos>;
  let component: Equipos;
  let http: HttpTestingController;
  const url = 'http://localhost:8080/api/equipos/pagina';
  const equipo: Equipo = {id: 1, codigoPatrimonial: 'EQ-1', nombre: 'PC', marca: null, modelo: null,
    estado: 'OPERATIVO', laboratorioId: 7};
  function responder(page: number, total = 21, content = [equipo]) {
    const req = http.expectOne(r => r.url === url && r.params.get('page') === String(page));
    req.flush({content, number: page, size: component.tamano(), totalElements: total,
      totalPages: Math.ceil(total / component.tamano()), first: page === 0,
      last: page + 1 >= Math.ceil(total / component.tamano())});
    http.expectOne('http://localhost:8080/api/laboratorios').flush([{id: 7, codigo: 'LAB-7', nombre: 'Redes', ubicacion: 'A'}]);
    http.expectOne(r => r.url === 'http://localhost:8080/api/equipos/resumen').flush([{estado: 'OPERATIVO', total}]);
    fixture.detectChanges();
  }
  beforeEach(async () => {
    await TestBed.configureTestingModule({imports: [Equipos], providers: [provideRouter([]),
      provideHttpClient(), provideHttpClientTesting(),
      {provide: AuthService, useValue: {rol: () => 'ADMIN'}}]}).compileComponents();
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Equipos);
    component = fixture.componentInstance;
    fixture.detectChanges();
    responder(0);
  });
  afterEach(() => http.verify());
  it('pide la siguiente página al backend y respeta los límites', () => {
    component.cambiarPagina(-1);
    http.expectNone(r => r.url === url);
    component.cambiarPagina(1);
    responder(1);
    expect(component.pagina()).toBe(1);
    expect(fixture.nativeElement.textContent).toContain('Página 2 de 3');
    component.cambiarPagina(3);
    http.expectNone(r => r.url === url);
  });
  it('reinicia la página al filtrar y envía el filtro al servidor', () => {
    component.cambiarPagina(1); responder(1);
    component.filtrar('7');
    const req = http.expectOne(r => r.url === url && r.params.get('laboratorioId') === '7');
    expect(req.request.params.get('page')).toBe('0');
    req.flush({content: [], number: 0, size: 10, totalElements: 0, totalPages: 0, first: true, last: true});
    http.expectOne('http://localhost:8080/api/laboratorios').flush([]);
    http.expectOne(r => r.url === 'http://localhost:8080/api/equipos/resumen').flush([]);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('No hay equipos para mostrar.');
  });
  it('tras borrar el último registro vuelve a una página existente', async () => {
    component.cambiarPagina(2); responder(2);
    component.solicitarEliminacion(equipo);
    component.confirmarEliminacion();
    http.expectOne('http://localhost:8080/api/equipos/1').flush(null);
    responder(2, 20, []);
    await Promise.resolve();
    responder(1, 20);
    expect(component.pagina()).toBe(1);
    expect(component.mensaje()).toBe('Equipo eliminado correctamente.');
  });
  it('presenta los conteos del resumen nativo de inventario', () => {
    const panel = fixture.nativeElement.querySelector('.resumen-inventario');
    expect(panel.textContent).toContain('de todos los laboratorios');
    expect(panel.textContent).toContain('21');
    expect(panel.textContent).toContain('OPERATIVO');
  });
});
