import { environment } from '../../environments/environment';
import { Component, inject, OnInit, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import { AuthService } from '../core/services/auth.service';

interface LaboratorioResumen {
  id: number;
  codigo: string;
  nombre: string;
  ubicacion: string;
}

@Component({
  imports: [RouterLink],
  selector: 'app-inicio',
  standalone: true,
  template: `
    <main class="pagina">
      <header class="cabecera">
        <div>
          <h1>Mantenimiento de laboratorios</h1>
          <p>
            Usuario: {{ auth.username() }}
            · Rol: {{ auth.rol() }}
          </p>
        </div>

        <button type="button" (click)="salir()">
          Cerrar sesión
        </button>
      </header>

        <nav aria-label="Navegación principal">
          <a routerLink="/laboratorios">Laboratorios</a>
          <span> · </span>
          <a routerLink="/equipos">Equipos</a>
          <span> · </span>
          <a routerLink="/solicitudes">Solicitudes</a>
        </nav>

      <section class="panel">
        <h2>Laboratorios registrados</h2>

        <button
          type="button"
          (click)="cargarLaboratorios()"
          [disabled]="cargando()"
        >
          {{ cargando() ? 'Cargando...' : 'Actualizar listado' }}
        </button>

        @if (mensaje()) {
          <p class="error" role="alert">{{ mensaje() }}</p>
        }

        @if (!cargando() && !mensaje()) {
          <p>Total: {{ laboratorios().length }}</p>

          <div class="tarjetas">
            @for (laboratorio of laboratorios(); track laboratorio.id) {
              <article>
                <h3>{{ laboratorio.nombre }}</h3>
                <p>Código: {{ laboratorio.codigo }}</p>
                <p>Ubicación: {{ laboratorio.ubicacion }}</p>
              </article>
            } @empty {
              <p>No hay laboratorios registrados.</p>
            }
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
      box-sizing: border-box;
      padding: 28px;
      background: #eef3f9;
    }

    .cabecera {
      display: flex;
      justify-content: space-between;
      align-items: center;
      flex-wrap: wrap;
      gap: 16px;
      margin-bottom: 24px;
    }

    h1, h2, h3 {
      color: #10184b;
    }

    .panel {
      padding: 24px;
      border-radius: 16px;
      background: white;
    }

    .tarjetas {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
      gap: 16px;
    }

    article {
      padding: 16px;
      border: 1px solid #d7dfeb;
      border-radius: 12px;
      overflow-wrap: anywhere;
    }

    button {
      padding: 12px 18px;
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

    button:focus-visible {
      outline: 3px solid #7ba7ff;
      outline-offset: 2px;
    }

    .error {
      color: #b42318;
    }

    @media (max-width: 480px) {
      .pagina {
        padding: 16px;
      }

      .tarjetas {
        grid-template-columns: 1fr;
      }
    }
  `]
})
export class Inicio implements OnInit {

  readonly auth = inject(AuthService);

  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  readonly laboratorios = signal<LaboratorioResumen[]>([]);
  readonly cargando = signal(false);
  readonly mensaje = signal('');

  ngOnInit(): void {
    this.cargarLaboratorios();
  }

  cargarLaboratorios(): void {
    if (this.cargando()) {
      return;
    }

    this.cargando.set(true);
    this.mensaje.set('');
    this.laboratorios.set([]);

    this.http.get<LaboratorioResumen[]>(
      `${environment.apiUrl}/laboratorios`
    ).pipe(
      finalize(() => this.cargando.set(false))
    ).subscribe({
      next: datos => {
        this.laboratorios.set(datos);
      },
      error: (error: HttpErrorResponse) => {
        this.mensaje.set(
          error.status === 403
            ? 'No tienes permiso para consultar los laboratorios.'
            : 'No se pudo cargar el listado de laboratorios.'
        );
      }
    });
  }

  salir(): void {
    this.auth.cerrarSesion();
    void this.router.navigateByUrl('/login');
  }
}