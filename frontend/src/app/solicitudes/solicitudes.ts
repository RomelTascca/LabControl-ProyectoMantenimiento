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
import { finalize, forkJoin, Observable, of } from 'rxjs';

import { AuthService } from '../core/services/auth.service';

import {
  Equipo,
  EquipoService
} from '../core/services/equipo.service';

import {
  EstadoSolicitud,
  Prioridad,
  Solicitud,
  SolicitudService,
  Tecnico
} from '../core/services/solicitud.service';

@Component({
  selector: 'app-solicitudes',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './solicitudes.html',
  styleUrl: './solicitudes.scss'
})
export class Solicitudes implements OnInit {

  readonly auth = inject(AuthService);

  private readonly fb = inject(FormBuilder);
  private readonly service = inject(SolicitudService);
  private readonly equipoService = inject(EquipoService);

  readonly solicitudes = signal<Solicitud[]>([]);
  readonly equipos = signal<Equipo[]>([]);
  readonly tecnicos = signal<Tecnico[]>([]);

  readonly cargando = signal(false);
  readonly guardando = signal(false);

  readonly ocupado = computed(
    () => this.cargando() || this.guardando()
  );

  readonly esAdmin = computed(
    () => this.auth.rol() === 'ADMIN'
  );

  readonly puedeRegistrar = computed(
    () => ['ADMIN', 'RESPONSABLE'].includes(this.auth.rol())
  );

  readonly editandoId = signal<number | null>(null);
  readonly pendienteEliminar = signal<Solicitud | null>(null);

  readonly mensaje = signal('');
  readonly esError = signal(false);

  readonly filtroEstado = signal('');

  readonly prioridades: Prioridad[] = ['BAJA', 'MEDIA', 'ALTA'];

  readonly estados: EstadoSolicitud[] = [
    'PENDIENTE',
    'EN_PROCESO',
    'FINALIZADA'
  ];

  readonly solicitudesFiltradas = computed(() => {
    const estado = this.filtroEstado();

    return estado === ''
      ? this.solicitudes()
      : this.solicitudes().filter(
          solicitud => solicitud.estado === estado
        );
  });

  readonly formulario = this.fb.nonNullable.group({
    descripcion: [
      '',
      [
        Validators.required,
        Validators.pattern(/\S/),
        Validators.maxLength(1000)
      ]
    ],
    prioridad: this.fb.nonNullable.control<Prioridad>(
      'MEDIA',
      Validators.required
    ),
    equipoId: [
      0,
      [Validators.required, Validators.min(1)]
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
    this.mensaje.set('');

    // Solo el administrador consulta la lista de técnicos.
    const tecnicos$ = this.esAdmin()
      ? this.service.listarTecnicos()
      : of<Tecnico[]>([]);

    forkJoin({
      solicitudes: this.service.listar(),
      equipos: this.equipoService.listar(),
      tecnicos: tecnicos$
    }).pipe(
      finalize(() => this.cargando.set(false))
    ).subscribe({
      next: datos => {
        this.solicitudes.set(datos.solicitudes);
        this.equipos.set(datos.equipos);
        this.tecnicos.set(datos.tecnicos);
      },
      error: (error: HttpErrorResponse) => {
        this.solicitudes.set([]);
        this.equipos.set([]);
        this.tecnicos.set([]);
        this.mostrarError(error);
      }
    });
  }

  filtrar(valor: string): void {
    this.filtroEstado.set(valor);
  }

  nombreEquipo(id: number): string {
    const equipo = this.equipos().find(item => item.id === id);

    return equipo
      ? `${equipo.codigoPatrimonial} — ${equipo.nombre}`
      : `Equipo ${id}`;
  }

  nombreTecnico(id: number | null): string {
    if (id === null) {
      return 'Sin asignar';
    }

    if (id === this.auth.usuarioId()) {
      return `${this.auth.username()} (tú)`;
    }

    return this.tecnicos().find(item => item.id === id)?.nombre
      ?? `Técnico ${id}`;
  }

  puedeEditar(solicitud: Solicitud): boolean {
    return solicitud.estado === 'PENDIENTE'
      && (
        this.esAdmin()
        || (
          this.auth.rol() === 'RESPONSABLE'
          && solicitud.solicitanteId === this.auth.usuarioId()
        )
      );
  }

  puedeAtender(solicitud: Solicitud): boolean {
    return solicitud.tecnicoId !== null
      && solicitud.estado !== 'FINALIZADA'
      && (
        this.esAdmin()
        || (
          this.auth.rol() === 'TECNICO'
          && solicitud.tecnicoId === this.auth.usuarioId()
        )
      );
  }

  guardar(): void {
    if (!this.puedeRegistrar() || this.ocupado()) {
      return;
    }

    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    const valores = this.formulario.getRawValue();
    const id = this.editandoId();

    if (id !== null) {
      const solicitud = this.solicitudes()
        .find(item => item.id === id);

      if (!solicitud || !this.puedeEditar(solicitud)) {
        this.esError.set(true);
        this.mensaje.set('No puedes editar esta solicitud.');
        return;
      }

      this.ejecutarCambio(
        this.service.actualizar(id, {
          descripcion: valores.descripcion.trim(),
          prioridad: valores.prioridad
        }),
        'Solicitud actualizada correctamente.',
        true
      );

      return;
    }

    const solicitanteId = this.auth.usuarioId();

    if (solicitanteId === null) {
      this.esError.set(true);
      this.mensaje.set(
        'No se encontró tu identificador. Cierra sesión e ingresa nuevamente.'
      );
      return;
    }

    this.ejecutarCambio(
      this.service.registrar({
        descripcion: valores.descripcion.trim(),
        prioridad: valores.prioridad,
        equipoId: valores.equipoId,
        solicitanteId
      }),
      'Solicitud registrada correctamente.',
      true
    );
  }

  editar(solicitud: Solicitud): void {
    if (!this.puedeEditar(solicitud) || this.ocupado()) {
      return;
    }

    this.editandoId.set(solicitud.id);
    this.pendienteEliminar.set(null);
    this.mensaje.set('');

    this.formulario.reset({
      descripcion: solicitud.descripcion,
      prioridad: solicitud.prioridad,
      equipoId: solicitud.equipoId
    });
  }

  cancelarEdicion(): void {
    this.editandoId.set(null);
    this.formulario.reset();
  }

  asignarTecnico(solicitud: Solicitud, valor: string): void {
    if (
      !this.esAdmin()
      || this.ocupado()
      || solicitud.estado !== 'PENDIENTE'
    ) {
      return;
    }

    const tecnicoId = Number(valor);

    if (
      !Number.isInteger(tecnicoId)
      || !this.tecnicos().some(tecnico => tecnico.id === tecnicoId)
    ) {
      this.esError.set(true);
      this.mensaje.set('Selecciona un técnico activo.');
      return;
    }

    this.ejecutarCambio(
      this.service.asignarTecnico(solicitud.id, tecnicoId),
      'Técnico asignado correctamente.'
    );
  }

  avanzarEstado(solicitud: Solicitud): void {
    if (!this.puedeAtender(solicitud) || this.ocupado()) {
      return;
    }

    const estado: EstadoSolicitud =
      solicitud.estado === 'PENDIENTE'
        ? 'EN_PROCESO'
        : 'FINALIZADA';

    this.ejecutarCambio(
      this.service.cambiarEstado(solicitud.id, estado),
      estado === 'EN_PROCESO'
        ? 'Atención iniciada correctamente.'
        : 'Mantenimiento finalizado correctamente.'
    );
  }

  solicitarEliminacion(solicitud: Solicitud): void {
    if (!this.puedeEditar(solicitud) || this.ocupado()) {
      return;
    }

    this.pendienteEliminar.set(solicitud);
    this.mensaje.set('');
  }

  confirmarEliminacion(): void {
    const solicitud = this.pendienteEliminar();

    if (
      !solicitud
      || !this.puedeEditar(solicitud)
      || this.ocupado()
    ) {
      return;
    }

    this.guardando.set(true);
    this.mensaje.set('');

    this.service.eliminar(solicitud.id).pipe(
      finalize(() => this.guardando.set(false))
    ).subscribe({
      next: () => {
        this.solicitudes.update(lista =>
          lista.filter(item => item.id !== solicitud.id)
        );

        if (this.editandoId() === solicitud.id) {
          this.cancelarEdicion();
        }

        this.pendienteEliminar.set(null);
        this.esError.set(false);
        this.mensaje.set('Solicitud eliminada correctamente.');
      },
      error: (error: HttpErrorResponse) => {
        this.pendienteEliminar.set(null);
        this.mostrarError(error);
      }
    });
  }

  private ejecutarCambio(
    peticion: Observable<Solicitud>,
    mensajeExito: string,
    limpiarFormulario = false
  ): void {
    this.guardando.set(true);
    this.mensaje.set('');

    peticion.pipe(
      finalize(() => this.guardando.set(false))
    ).subscribe({
      next: solicitud => {
        this.solicitudes.update(lista =>
          lista.some(item => item.id === solicitud.id)
            ? lista.map(item =>
                item.id === solicitud.id ? solicitud : item
              )
            : [...lista, solicitud]
        );

        if (limpiarFormulario) {
          this.cancelarEdicion();
        }

        this.esError.set(false);
        this.mensaje.set(mensajeExito);
      },
      error: (error: HttpErrorResponse) => {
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