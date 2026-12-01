import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { beforeEach, afterEach, describe, expect, it, vi } from 'vitest';
import { environment } from '../../../environments/environment';
import { AuthService } from '../services/auth.service';
import { authInterceptor } from './auth.interceptor';

describe('API con misma procedencia en despliegue HTTPS', () => {
  let http: HttpClient;
  let control: HttpTestingController;
  let anterior: string;
  const auth = { obtenerToken: () => 'jwt-prueba', cerrarSesion: vi.fn() };
  beforeEach(() => {
    anterior = environment.apiUrl;
    environment.apiUrl = '/api';
    TestBed.configureTestingModule({providers: [provideRouter([]),
      provideHttpClient(withInterceptors([authInterceptor])), provideHttpClientTesting(),
      {provide: AuthService, useValue: auth}]});
    http = TestBed.inject(HttpClient);
    control = TestBed.inject(HttpTestingController);
  });
  afterEach(() => { control.verify(); environment.apiUrl = anterior; vi.restoreAllMocks(); });
  it('adjunta JWT a peticiones relativas protegidas', () => {
    http.get('/api/equipos/resumen').subscribe();
    const req = control.expectOne('/api/equipos/resumen');
    expect(req.request.headers.get('Authorization')).toBe('Bearer jwt-prueba');
    req.flush([]);
  });
  it('permite registro público sin adjuntar JWT', () => {
    http.post('/api/usuarios/registro', {}).subscribe();
    const req = control.expectOne('/api/usuarios/registro');
    expect(req.request.headers.has('Authorization')).toBe(false);
    req.flush({});
  });
  it('no envía el token a otra procedencia', () => {
    http.get('https://example.com/api/equipos').subscribe();
    const req = control.expectOne('https://example.com/api/equipos');
    expect(req.request.headers.has('Authorization')).toBe(false);
    req.flush([]);
  });
  it('cierra sesión y navega a login ante JWT rechazado', () => {
    const navegar = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    http.get('/api/equipos').subscribe({error: () => {}});
    control.expectOne('/api/equipos').flush({}, {status: 401, statusText: 'Unauthorized'});
    expect(navegar).toHaveBeenCalledWith('/login');
    expect(auth.cerrarSesion).toHaveBeenCalled();
  });
});
