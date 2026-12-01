import {
  ComponentFixture,
  TestBed
} from '@angular/core/testing';

import { provideHttpClient } from '@angular/common/http';

import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import { provideRouter, Router } from '@angular/router';

import {
  afterEach,
  beforeEach,
  describe,
  expect,
  it,
  vi
} from 'vitest';

import { Login } from './login';
import { AuthService } from '../core/services/auth.service';

describe('Login', () => {

  const URL = 'http://localhost:8080/api/auth/login';

  let fixture: ComponentFixture<Login>;
  let component: Login;
  let http: HttpTestingController;
  let auth: AuthService;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);
    router = TestBed.inject(Router);

    vi.spyOn(router, 'navigateByUrl')
      .mockResolvedValue(true);

    fixture = TestBed.createComponent(Login);
    component = fixture.componentInstance;

    fixture.detectChanges();
  });

  afterEach(() => {
    http.verify();
    vi.restoreAllMocks();
  });

  it('impide enviar el formulario vacío', () => {
    component.ingresar();

    http.expectNone(URL);

    expect(component.formulario.invalid).toBe(true);

    expect(
      component.formulario.controls.username.touched
    ).toBe(true);

    expect(
      component.formulario.controls.password.touched
    ).toBe(true);

    expect(component.cargando()).toBe(false);
  });

  it('envía credenciales, guarda el token y navega al inicio', () => {
    component.formulario.setValue({
      username: 'responsable_solicitudes',
      password: 'PruebaLab2026!'
    });

    component.ingresar();

    expect(component.cargando()).toBe(true);

    const peticion = http.expectOne(URL);

    expect(peticion.request.method).toBe('POST');

    expect(peticion.request.body).toEqual({
      username: 'responsable_solicitudes',
      password: 'PruebaLab2026!'
    });

    peticion.flush({
      accessToken: 'token-de-prueba',
      tokenType: 'Bearer',
      expiresIn: 3600,
      usuarioId: 10,
      username: 'responsable_solicitudes',
      rol: 'RESPONSABLE'
    });

    expect(auth.obtenerToken()).toBe('token-de-prueba');
    expect(auth.usuarioId()).toBe(10);
    expect(auth.rol()).toBe('RESPONSABLE');

    expect(component.cargando()).toBe(false);

    expect(
      component.formulario.controls.password.value
    ).toBe('');

    expect(router.navigateByUrl)
      .toHaveBeenCalledWith('/inicio');
  });

  it('muestra un error y no inicia sesión cuando recibe 401', () => {
    component.formulario.setValue({
      username: 'responsable_solicitudes',
      password: 'Incorrecta123!'
    });

    component.ingresar();

    const peticion = http.expectOne(URL);

    peticion.flush(
      {
        mensaje: 'Credenciales incorrectas'
      },
      {
        status: 401,
        statusText: 'Unauthorized'
      }
    );

    fixture.detectChanges();

    expect(component.mensaje()).toBe(
      'Usuario o contraseña incorrectos.'
    );

    expect(component.accesoCorrecto()).toBe(false);
    expect(component.cargando()).toBe(false);
    expect(auth.obtenerToken()).toBeNull();

    expect(router.navigateByUrl).not.toHaveBeenCalled();

    const pantalla = fixture.nativeElement as HTMLElement;

    expect(pantalla.textContent).toContain(
      'Usuario o contraseña incorrectos.'
    );
  });
  it('ofrece el enlace público para crear una cuenta', () => {
    const enlace = fixture.nativeElement.querySelector('a[href="/registro"]');
    expect(enlace).not.toBeNull();
    expect(enlace.textContent).toContain('Crear cuenta');
  });
});