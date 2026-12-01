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
import { finalize, forkJoin } from 'rxjs';

import { AuthService } from '../core/services/auth.service';

import {
  Equipo,
  EquipoRequest,
  EquipoService,
  EstadoEquipo
} from '../core/services/equipo.service';

import {
  Laboratorio,
  LaboratorioService
} from '../core/services/laboratorio.service';

@Component({
  selector: 'app-equipos',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './equipos.html',
  styleUrl: './equipos.scss'
})
export class Equipos implements OnInit {

  private readonly fb = inject(FormBuilder);
  private readonly service = inject(EquipoService);
  private readonly laboratorioService = inject(LaboratorioService);
  private readonly auth = inject(AuthService);

  readonly equipos = signal<Equipo[]>([]);
  readonly resumen = signal<{estado: string; total: number}[]>([]);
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
  readonly pendienteEliminar = signal<Equipo | null>(null);

  readonly mensaje = signal('');
  readonly esError = signal(false);
  readonly filtroLaboratorio = signal(0);

  readonly estados: EstadoEquipo[] = [
    'OPERATIVO',
    'AVERIADO',
    'EN_MANTENIMIENTO'
  ];

  readonly pagina = signal(0);
  readonly tamano = signal(10);
  readonly total = signal(0);
  readonly totalPaginas = signal(0);
  readonly busqueda = signal('');
  readonly filtroEstado = signal('');
  readonly equiposFiltrados = this.equipos;

  readonly formulario = this.fb.nonNullable.group({
    codigoPatrimonial: [
      '',
      [
        Validators.required,
        Validators.pattern(/\S/),
        Validators.maxLength(50)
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
    marca: ['', Validators.maxLength(80)],
    modelo: ['', Validators.maxLength(80)],
    estado: this.fb.nonNullable.control<EstadoEquipo>(
      'OPERATIVO',
      Validators.required
    ),
    laboratorioId: [
      0,
      [Validators.required, Validators.min(1)]
    ]
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(limpiarMensaje = true): void {
    if (this.ocupado()) {
      return;
    }

    this.cargando.set(true);
    if (limpiarMensaje) this.mensaje.set('');

    forkJoin({
      equipos: this.service.paginar(this.pagina(), this.tamano(),
        this.filtroLaboratorio(), this.busqueda(), this.filtroEstado()),
      laboratorios: this.laboratorioService.listar(),
      resumen: this.service.resumen(this.filtroLaboratorio())
    }).pipe(
      finalize(() => this.cargando.set(false))
    ).subscribe({
      next: datos => {
        this.equipos.set(datos.equipos.content);
        this.resumen.set(datos.resumen);
        this.total.set(datos.equipos.totalElements);
        this.totalPaginas.set(datos.equipos.totalPages);
        // Si se elimina el último elemento, volver a la última página válida.
        if (this.pagina() > 0 && this.pagina() >= datos.equipos.totalPages) {
          this.pagina.set(Math.max(0, datos.equipos.totalPages - 1));
          queueMicrotask(() => this.cargar(false));
        }
        this.laboratorios.set(datos.laboratorios);
      },
      error: (error: HttpErrorResponse) => {
        this.equipos.set([]);
        this.resumen.set([]);
        this.total.set(0);
        this.totalPaginas.set(0);
        this.laboratorios.set([]);
        this.mostrarError(error);
      }
    });
  }

  filtrar(valor: string): void {
    this.filtroLaboratorio.set(Number(valor));
    this.pagina.set(0);
    this.cargar();
  }

  cambiarPagina(destino: number): void {
    if (this.ocupado() || destino < 0 || destino >= this.totalPaginas()) return;
    this.pagina.set(destino);
    this.cargar();
  }

  cambiarTamano(valor: string): void {
    this.tamano.set(Number(valor));
    this.pagina.set(0);
    this.cargar();
  }

  buscar(texto: string, estado: string): void {
    this.busqueda.set(texto.trim());
    this.filtroEstado.set(estado);
    this.pagina.set(0);
    this.cargar();
  }

  nombreLaboratorio(id: number): string {
    return this.laboratorios()
      .find(laboratorio => laboratorio.id === id)
      ?.nombre ?? `Laboratorio ${id}`;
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

    const datos: EquipoRequest = {
      codigoPatrimonial: valores.codigoPatrimonial.trim(),
      nombre: valores.nombre.trim(),
      marca: valores.marca.trim(),
      modelo: valores.modelo.trim(),
      estado: valores.estado,
      laboratorioId: valores.laboratorioId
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
      next: equipo => {
        this.cancelarEdicion();
        this.esError.set(false);

        this.mensaje.set(
          id === null
            ? 'Equipo registrado correctamente.'
            : 'Equipo actualizado correctamente.'
        );
        this.guardando.set(false);
        this.cargar(false);
      },
      error: (error: HttpErrorResponse) => {
        this.mostrarError(error);
      }
    });
  }

  editar(equipo: Equipo): void {
    if (!this.esAdmin() || this.ocupado()) {
      return;
    }

    this.editandoId.set(equipo.id);
    this.pendienteEliminar.set(null);
    this.mensaje.set('');

    this.formulario.reset({
      codigoPatrimonial: equipo.codigoPatrimonial,
      nombre: equipo.nombre,
      marca: equipo.marca ?? '',
      modelo: equipo.modelo ?? '',
      estado: equipo.estado,
      laboratorioId: equipo.laboratorioId
    });
  }

  cancelarEdicion(): void {
    this.editandoId.set(null);
    this.formulario.reset();
  }

  solicitarEliminacion(equipo: Equipo): void {
    if (!this.esAdmin() || this.ocupado()) {
      return;
    }

    this.pendienteEliminar.set(equipo);
    this.mensaje.set('');
  }

  confirmarEliminacion(): void {
    const equipo = this.pendienteEliminar();

    if (!equipo || !this.esAdmin() || this.ocupado()) {
      return;
    }

    this.guardando.set(true);
    this.mensaje.set('');

    this.service.eliminar(equipo.id).pipe(
      finalize(() => this.guardando.set(false))
    ).subscribe({
      next: () => {
        if (this.editandoId() === equipo.id) {
          this.cancelarEdicion();
        }

        this.pendienteEliminar.set(null);
        this.esError.set(false);
        this.mensaje.set('Equipo eliminado correctamente.');
        this.guardando.set(false);
        this.cargar(false);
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