import {
  Component,
  computed,
  inject,
  OnInit,
  signal
} from '@angular/core';

import { HttpErrorResponse } from '@angular/common/http';

import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import { AuthService } from '../core/services/auth.service';

import {
  Laboratorio,
  LaboratorioService
} from '../core/services/laboratorio.service';

@Component({
  selector: 'app-laboratorios',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <main class="pagina">
      <header class="cabecera">
        <div>
          <h1>Laboratorios</h1>
          <p>Consulta y administración de laboratorios universitarios.</p>
        </div>

        <a routerLink="/inicio">Volver al inicio</a>
      </header>

      @if (mensaje()) {
        <p
          class="aviso"
          [attr.role]="esError() ? 'alert' : 'status'"
          [class.error]="esError()"
        >
          {{ mensaje() }}
        </p>
      }

      @if (esAdmin()) {
        <section class="panel">
          <h2>
            {{ editandoId() !== null
              ? 'Editar laboratorio'
              : 'Registrar laboratorio' }}
          </h2>

          <form
            [formGroup]="formulario"
            (ngSubmit)="guardar()"
            novalidate
          >
            <fieldset [disabled]="ocupado()">
              <div class="campos">
                <div>
                  <label for="codigo">Código</label>
                  <input
                    id="codigo"
                    formControlName="codigo"
                    maxlength="30"
                  >

                  @if (
                    formulario.controls.codigo.touched &&
                    formulario.controls.codigo.invalid
                  ) {
                    <small class="error">
                      Código obligatorio, máximo 30 caracteres.
                    </small>
                  }
                </div>

                <div>
                  <label for="nombre">Nombre</label>
                  <input
                    id="nombre"
                    formControlName="nombre"
                    maxlength="100"
                  >

                  @if (
                    formulario.controls.nombre.touched &&
                    formulario.controls.nombre.invalid
                  ) {
                    <small class="error">
                      Nombre obligatorio, máximo 100 caracteres.
                    </small>
                  }
                </div>

                <div>
                  <label for="ubicacion">Ubicación</label>
                  <input
                    id="ubicacion"
                    formControlName="ubicacion"
                    maxlength="150"
                  >

                  @if (
                    formulario.controls.ubicacion.touched &&
                    formulario.controls.ubicacion.invalid
                  ) {
                    <small class="error">
                      Ubicación obligatoria, máximo 150 caracteres.
                    </small>
                  }
                </div>
              </div>

              <div class="acciones">
                <button type="submit">
                  {{ ocupado()
                    ? 'Procesando...'
                    : editandoId() !== null
                      ? 'Guardar cambios'
                      : 'Registrar' }}
                </button>

                @if (editandoId() !== null) {
                  <button
                    type="button"
                    class="secundario"
                    (click)="cancelarEdicion()"
                  >
                    Cancelar edición
                  </button>
                }
              </div>
            </fieldset>
          </form>
        </section>
      }

      <section class="panel">
        <div class="cabecera">
          <h2>Listado de laboratorios</h2>

          <button
            type="button"
            [disabled]="ocupado()"
            (click)="cargar()"
          >
            Actualizar
          </button>
        </div>

        @if (cargando()) {
          <p>Cargando laboratorios...</p>
        } @else {
          <div class="tabla-contenedor">
            <table>
              <thead>
                <tr>
                  <th>Código</th>
                  <th>Nombre</th>
                  <th>Ubicación</th>

                  @if (esAdmin()) {
                    <th>Acciones</th>
                  }
                </tr>
              </thead>

              <tbody>
                @for (lab of laboratorios(); track lab.id) {
                  <tr>
                    <td>{{ lab.codigo }}</td>
                    <td>{{ lab.nombre }}</td>
                    <td>{{ lab.ubicacion }}</td>

                    @if (esAdmin()) {
                      <td>
                        <div class="acciones">
                          <button
                            type="button"
                            [disabled]="ocupado()"
                            (click)="editar(lab)"
                          >
                            Editar
                          </button>

                          <button
                            type="button"
                            class="peligro"
                            [disabled]="ocupado()"
                            (click)="solicitarEliminacion(lab)"
                          >
                            Eliminar
                          </button>
                        </div>
                      </td>
                    }
                  </tr>
                } @empty {
                  <tr>
                    <td [attr.colspan]="esAdmin() ? 4 : 3">
                      No hay laboratorios para mostrar.
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        }

        @if (pendienteEliminar(); as laboratorio) {
          <div class="confirmacion">
            <p>
              ¿Eliminar el laboratorio
              <strong>{{ laboratorio.nombre }}</strong>?
            </p>

            <div class="acciones">
              <button
                type="button"
                class="peligro"
                [disabled]="ocupado()"
                (click)="confirmarEliminacion()"
              >
                Confirmar eliminación
              </button>

              <button
                type="button"
                class="secundario"
                [disabled]="ocupado()"
                (click)="pendienteEliminar.set(null)"
              >
                Cancelar
              </button>
            </div>
          </div>
        }
      </section>
    </main>
  `,
  styles: [`
    :host {
      display: block;
      font-family: Arial, sans-serif;
      color: #23314b;
    }

    .pagina {
      min-height: 100vh;
      padding: 28px;
      box-sizing: border-box;
      background: #eef3f9;
    }

    .cabecera, .acciones {
      display: flex;
      align-items: center;
      flex-wrap: wrap;
      gap: 12px;
    }

    .cabecera {
      justify-content: space-between;
      margin-bottom: 20px;
    }

    h1, h2 {
      color: #10184b;
    }

    a {
      color: #202e78;
      font-weight: bold;
    }

    .panel {
      padding: 24px;
      margin-bottom: 24px;
      border-radius: 14px;
      background: white;
    }

    fieldset {
      border: 0;
      padding: 0;
      margin: 0;
      min-width: 0;
    }

    .campos {
      display: grid;
      grid-template-columns: repeat(3, minmax(0, 1fr));
      gap: 18px;
      margin-bottom: 20px;
    }

    label {
      display: block;
      margin-bottom: 8px;
      font-weight: bold;
    }

    input {
      width: 100%;
      padding: 12px;
      box-sizing: border-box;
      border: 1px solid #a8b5c8;
      border-radius: 8px;
      font: inherit;
    }

    button {
      padding: 10px 16px;
      border: 0;
      border-radius: 8px;
      background: #10184b;
      color: white;
      cursor: pointer;
    }

    button:disabled {
      opacity: 0.6;
      cursor: wait;
    }

    button:focus-visible, input:focus-visible, a:focus-visible {
      outline: 3px solid #7ba7ff;
      outline-offset: 2px;
    }

    .secundario {
      background: #e7edf6;
      color: #23314b;
    }

    .peligro {
      background: #a92323;
    }

    .tabla-contenedor {
      overflow-x: auto;
    }

    table {
      width: 100%;
      border-collapse: collapse;
    }

    th, td {
      padding: 14px;
      border-bottom: 1px solid #d7dfeb;
      text-align: left;
      overflow-wrap: anywhere;
    }

    th {
      background: #f3f6fb;
    }

    .aviso, .confirmacion {
      padding: 16px;
      border-radius: 8px;
      background: #e4f2e9;
    }

    .confirmacion {
      margin-top: 20px;
      background: #fff1e4;
    }

    .error {
      color: #b42318;
    }

    .aviso {
      color: #176b3a;
    }

    /* Corrección Entrega 5: los errores ya no usan el fondo verde de éxito */
    .aviso.error {
      background: #fff0ee;
      color: #b42318;
      border: 1px solid #f4c7c1;
      /* styles.scss define .error con 12px para los campos */
      font-size: 1rem;
    }

    small {
      display: block;
      margin-top: 6px;
    }

    @media (max-width: 768px) {
      .pagina {
        padding: 16px;
      }

      .campos {
        grid-template-columns: 1fr;
      }

      .panel {
        padding: 18px;
      }
    }
  `]
})
export class Laboratorios implements OnInit {

  private readonly fb = inject(FormBuilder);
  private readonly service = inject(LaboratorioService);
  private readonly auth = inject(AuthService);

  readonly laboratorios = signal<Laboratorio[]>([]);

  readonly cargando = signal(false);
  readonly guardando = signal(false);

  readonly ocupado = computed(
    () => this.cargando() || this.guardando()
  );

  readonly esAdmin = computed(
    () => this.auth.rol() === 'ADMIN'
  );

  readonly editandoId = signal<number | null>(null);
  readonly pendienteEliminar = signal<Laboratorio | null>(null);

  readonly mensaje = signal('');
  readonly esError = signal(false);

  readonly formulario = this.fb.nonNullable.group({
    codigo: [
      '',
      [
        Validators.required,
        Validators.pattern(/\S/),
        Validators.maxLength(30)
      ]
    ],
    nombre: [
      '',
      [
        Validators.required,
        Validators.pattern(/\S/),
        Validators.maxLength(100)
      ]
    ],
    ubicacion: [
      '',
      [
        Validators.required,
        Validators.pattern(/\S/),
        Validators.maxLength(150)
      ]
    ]
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    if (this.ocupado()) {
      return;
    }

    this.cargando.set(true);

    this.service.listar()
      .pipe(finalize(() => this.cargando.set(false)))
      .subscribe({
        next: datos => {
          this.laboratorios.set(datos);
        },
        error: (error: HttpErrorResponse) => {
          this.laboratorios.set([]);
          this.mostrarError(error);
        }
      });
  }

  guardar(): void {
    if (!this.esAdmin() || this.ocupado()) {
      return;
    }

    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    const valores = this.formulario.getRawValue();

    const datos = {
      codigo: valores.codigo.trim(),
      nombre: valores.nombre.trim(),
      ubicacion: valores.ubicacion.trim()
    };

    const id = this.editandoId();

    const peticion = id === null
      ? this.service.registrar(datos)
      : this.service.actualizar(id, datos);

    this.guardando.set(true);
    this.mensaje.set('');

    peticion.pipe(
      finalize(() => this.guardando.set(false))
    ).subscribe({
      next: laboratorio => {
        this.laboratorios.update(lista =>
          id === null
            ? [...lista, laboratorio]
            : lista.map(item =>
                item.id === laboratorio.id
                  ? laboratorio
                  : item
              )
        );

        this.cancelarEdicion();
        this.esError.set(false);

        this.mensaje.set(
          id === null
            ? 'Laboratorio registrado correctamente.'
            : 'Laboratorio actualizado correctamente.'
        );
      },
      error: (error: HttpErrorResponse) => {
        this.mostrarError(error);
      }
    });
  }

  editar(laboratorio: Laboratorio): void {
    if (!this.esAdmin() || this.ocupado()) {
      return;
    }

    this.pendienteEliminar.set(null);
    this.editandoId.set(laboratorio.id);
    this.mensaje.set('');

    this.formulario.reset({
      codigo: laboratorio.codigo,
      nombre: laboratorio.nombre,
      ubicacion: laboratorio.ubicacion
    });
  }

  cancelarEdicion(): void {
    this.editandoId.set(null);
    this.formulario.reset();
  }

  solicitarEliminacion(laboratorio: Laboratorio): void {
    if (!this.esAdmin() || this.ocupado()) {
      return;
    }

    this.pendienteEliminar.set(laboratorio);
    this.mensaje.set('');
  }

  confirmarEliminacion(): void {
    const laboratorio = this.pendienteEliminar();

    if (!laboratorio || !this.esAdmin() || this.ocupado()) {
      return;
    }

    this.guardando.set(true);
    this.mensaje.set('');

    this.service.eliminar(laboratorio.id).pipe(
      finalize(() => this.guardando.set(false))
    ).subscribe({
      next: () => {
        this.laboratorios.update(lista =>
          lista.filter(item => item.id !== laboratorio.id)
        );

        if (this.editandoId() === laboratorio.id) {
          this.cancelarEdicion();
        }

        this.pendienteEliminar.set(null);
        this.esError.set(false);
        this.mensaje.set('Laboratorio eliminado correctamente.');
      },
      error: (error: HttpErrorResponse) => {
        this.pendienteEliminar.set(null);
        this.mostrarError(error);
      }
    });
  }

  private mostrarError(error: HttpErrorResponse): void {
    this.esError.set(true);

    if (error.status === 0) {
      this.mensaje.set('No se pudo conectar con la API.');
      return;
    }

    if (error.status === 403) {
      this.mensaje.set('No tienes permiso para esta operación.');
      return;
    }

    if (error.status === 401) {
      this.mensaje.set('Tu sesión terminó. Inicia sesión nuevamente.');
      return;
    }

    const mensajeBackend = error.error?.mensaje;

    this.mensaje.set(
      typeof mensajeBackend === 'string'
        ? mensajeBackend
        : 'No se pudo completar la operación.'
    );
  }
}