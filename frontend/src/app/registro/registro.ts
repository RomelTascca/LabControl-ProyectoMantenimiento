import { Component, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';

import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators
} from '@angular/forms';

import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import { RegistroService } from '../core/services/registro.service';

function validarPasswords(
  control: AbstractControl
): ValidationErrors | null {

  return control.get('password')?.value ===
    control.get('confirmarPassword')?.value
      ? null
      : { passwordsDiferentes: true };
}

function validarBytesPassword(
  control: AbstractControl
): ValidationErrors | null {

  const valor = control.value;

  if (typeof valor !== 'string' || valor.length === 0) {
    return null;
  }

  return new TextEncoder().encode(valor).length > 72
    ? { passwordDemasiadoLarga: true }
    : null;
}

@Component({
  selector: 'app-registro',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './registro.html',
  styleUrl: './registro.scss'
})
export class Registro {

  private readonly fb = inject(FormBuilder);
  private readonly service = inject(RegistroService);

  readonly cargando = signal(false);
  readonly mensaje = signal('');
  readonly esError = signal(false);
  readonly mostrarPassword = signal(false);

  readonly erroresBackend = signal<
    { campo: string; mensaje: string }[]
  >([]);

  readonly formulario = this.fb.nonNullable.group({
    nombre: [
      '',
      [
        Validators.required,
        Validators.pattern(/\S/),
        Validators.minLength(3),
        Validators.maxLength(100)
      ]
    ],
    username: [
      '',
      [
        Validators.required,
        Validators.minLength(4),
        Validators.maxLength(50),
        Validators.pattern(/^[a-zA-Z0-9._-]+$/)
      ]
    ],
    email: [
      '',
      [
        Validators.required,
        Validators.email,
        Validators.maxLength(120)
      ]
    ],
    password: [
      '',
      [
        Validators.required,
        Validators.minLength(8),
        validarBytesPassword
      ]
    ],
    confirmarPassword: [
      '',
      Validators.required
    ]
  }, {
    validators: validarPasswords
  });

  cambiarVisibilidad(): void {
    this.mostrarPassword.update(valor => !valor);
  }

  registrar(): void {
    if (this.cargando()) {
      return;
    }

    this.mensaje.set('');
    this.erroresBackend.set([]);
    this.esError.set(false);

    // Normaliza los datos de texto antes de validarlos.
    const valoresIniciales = this.formulario.getRawValue();

    this.formulario.patchValue({
      nombre: valoresIniciales.nombre.trim(),
      username: valoresIniciales.username.trim(),
      email: valoresIniciales.email.trim()
    });

    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      this.esError.set(true);
      this.mensaje.set('Revisa los campos del formulario.');
      return;
    }

    const datos = this.formulario.getRawValue();

    this.cargando.set(true);

    this.service.registrar({
      nombre: datos.nombre,
      username: datos.username,
      email: datos.email,
      password: datos.password
    }).pipe(
      finalize(() => this.cargando.set(false))
    ).subscribe({
      next: usuario => {
        this.esError.set(false);

        this.mensaje.set(
          `Cuenta creada para ${usuario.username}. `
          + 'Ya puedes iniciar sesión como RESPONSABLE.'
        );

        this.formulario.reset();
        this.mostrarPassword.set(false);
      },

      error: (error: HttpErrorResponse) => {
        this.esError.set(true);

        if (error.status === 0) {
          this.mensaje.set(
            'No se pudo conectar con la API. '
            + 'Comprueba que el backend esté encendido.'
          );
          return;
        }

        const mensajeBackend = error.error?.mensaje;

        this.mensaje.set(
          typeof mensajeBackend === 'string'
            ? mensajeBackend
            : 'No se pudo registrar la cuenta.'
        );

        const campos = error.error?.campos;

        if (
          campos
          && typeof campos === 'object'
          && !Array.isArray(campos)
        ) {
          this.erroresBackend.set(
            Object.entries(campos).map(([campo, valor]) => ({
              campo,
              mensaje: String(valor)
            }))
          );
        }
      }
    });
  }
}