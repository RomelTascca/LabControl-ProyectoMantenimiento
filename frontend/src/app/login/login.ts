import { Component, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';

import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import { finalize } from 'rxjs';

import { AuthService } from '../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.scss'
})
export class Login {

  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);

  readonly auth = inject(AuthService);

  readonly titulo = 'Mantenimiento de laboratorios';

  readonly cargando = signal(false);
  readonly mensaje = signal('');
  readonly accesoCorrecto = signal(false);
  readonly mostrarPassword = signal(false);

  readonly formulario = this.fb.nonNullable.group({
    username: [
      '',
      [Validators.required, Validators.maxLength(50)]
    ],
    password: [
      '',
      [Validators.required]
    ]
  });

  ingresar(): void {
    if (this.cargando()) {
      return;
    }

    this.mensaje.set('');
    this.accesoCorrecto.set(false);

    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    this.cargando.set(true);

    const datos = this.formulario.getRawValue();

    this.auth.login({
      username: datos.username.trim(),
      password: datos.password
    }).pipe(
      finalize(() => this.cargando.set(false))
    ).subscribe({
        next: () => {
          this.formulario.controls.password.reset();
          this.accesoCorrecto.set(true);
          this.mensaje.set('Inicio de sesión correcto.');

          void this.router.navigateByUrl('/inicio');
        },

      error: (error: HttpErrorResponse) => {
        if (error.status === 401) {
          this.mensaje.set('Usuario o contraseña incorrectos.');
        } else if (error.status === 0) {
          this.mensaje.set(
            'No se pudo conectar con la API. Revisa el backend y CORS.'
          );
        } else if (error.status === 400) {
          this.mensaje.set('Revisa los datos ingresados.');
        } else {
          this.mensaje.set(
            'No se pudo iniciar sesión. Inténtalo nuevamente.'
          );
        }
      }
    });
  }

  cambiarVisibilidad(): void {
    this.mostrarPassword.update(valor => !valor);
  }

  salir(): void {
    this.auth.cerrarSesion();
    this.accesoCorrecto.set(false);
    this.mensaje.set('');
    this.formulario.reset();
  }
}