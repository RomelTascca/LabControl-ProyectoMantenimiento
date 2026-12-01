import {
  ComponentFixture,
  TestBed
} from '@angular/core/testing';

import {
  provideHttpClient,
  withInterceptors
} from '@angular/common/http';

import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import { provideRouter } from '@angular/router';

import {
  afterEach,
  beforeEach,
  describe,
  expect,
  it
} from 'vitest';

import { Registro } from './registro';

import {
  authInterceptor
} from '../core/interceptors/auth.interceptor';

import {
  erroresInterceptor
} from '../core/interceptors/errores.interceptor';

describe('Registro', () => {

  const URL = 'http://localhost:8080/api/usuarios/registro';

  let fixture: ComponentFixture<Registro>;
  let component: Registro;
  let http: HttpTestingController;

  function completarFormulario(): void {
    component.formulario.setValue({
      nombre: 'Santiago Lovón',
      username: 'santiago_prueba',
      email: 'santiago.prueba@example.com',
      password: 'PruebaLab2026!',
      confirmarPassword: 'PruebaLab2026!'
    });
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Registro],
      providers: [
        provideRouter([]),
        provideHttpClient(
          withInterceptors([
            authInterceptor,
            erroresInterceptor
          ])
        ),
        provideHttpClientTesting()
      ]
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);

    fixture = TestBed.createComponent(Registro);
    component = fixture.componentInstance;

    fixture.detectChanges();
  });

  afterEach(() => {
    http.verify();
  });

  it('impide registrar un formulario vacío', () => {
    component.registrar();

    http.expectNone(URL);

    expect(component.formulario.invalid).toBe(true);
    expect(component.esError()).toBe(true);
    expect(component.cargando()).toBe(false);

    expect(component.mensaje()).toBe(
      'Revisa los campos del formulario.'
    );
  });

  it('impide enviar contraseñas diferentes', () => {
    completarFormulario();

    component.formulario.controls.confirmarPassword
      .setValue('OtraClave2026!');

    component.registrar();

    http.expectNone(URL);

    expect(
      component.formulario.hasError('passwordsDiferentes')
    ).toBe(true);
  });

  it('registra sin token y muestra la confirmación', () => {
    completarFormulario();

    component.registrar();

    expect(component.cargando()).toBe(true);

    const peticion = http.expectOne(URL);

    expect(peticion.request.method).toBe('POST');

    expect(
      peticion.request.headers.has('Authorization')
    ).toBe(false);

    expect(peticion.request.body).toEqual({
      nombre: 'Santiago Lovón',
      username: 'santiago_prueba',
      email: 'santiago.prueba@example.com',
      password: 'PruebaLab2026!'
    });

    expect(peticion.request.body.rol).toBeUndefined();

    expect(
      peticion.request.body.confirmarPassword
    ).toBeUndefined();

    peticion.flush({
      id: 15,
      nombre: 'Santiago Lovón',
      username: 'santiago_prueba',
      email: 'santiago.prueba@example.com',
      rol: 'RESPONSABLE',
      activo: true
    }, {
      status: 201,
      statusText: 'Created'
    });

    fixture.detectChanges();

    expect(component.cargando()).toBe(false);
    expect(component.esError()).toBe(false);

    expect(component.mensaje()).toContain(
      'Cuenta creada para santiago_prueba'
    );

    expect(
      component.formulario.controls.password.value
    ).toBe('');

    const pantalla = fixture.nativeElement as HTMLElement;

    expect(pantalla.textContent).toContain(
      'Ya puedes iniciar sesión como RESPONSABLE.'
    );
  });

  it('muestra el conflicto cuando el username ya existe', () => {
    completarFormulario();

    component.registrar();

    const peticion = http.expectOne(URL);

    peticion.flush(
      {
        mensaje: 'El nombre de usuario ya está registrado'
      },
      {
        status: 409,
        statusText: 'Conflict'
      }
    );

    fixture.detectChanges();

    expect(component.esError()).toBe(true);
    expect(component.cargando()).toBe(false);

    expect(component.mensaje()).toBe(
      'El nombre de usuario ya está registrado'
    );

    // Conserva los datos para que el usuario pueda corregirlos.
    expect(
      component.formulario.controls.username.value
    ).toBe('santiago_prueba');
  });

  it('muestra los errores por campo enviados por el backend', () => {
    completarFormulario();

    component.registrar();

    const peticion = http.expectOne(URL);

    peticion.flush(
      {
        mensaje: 'Revisa los campos del formulario',
        campos: {
          email: 'El correo electrónico no es válido'
        }
      },
      {
        status: 400,
        statusText: 'Bad Request'
      }
    );

    fixture.detectChanges();

    expect(component.esError()).toBe(true);
    expect(component.cargando()).toBe(false);

    expect(component.erroresBackend()).toEqual([
      {
        campo: 'email',
        mensaje: 'El correo electrónico no es válido'
      }
    ]);

    const pantalla = fixture.nativeElement as HTMLElement;

    expect(pantalla.textContent).toContain(
      'El correo electrónico no es válido'
    );
  });
});