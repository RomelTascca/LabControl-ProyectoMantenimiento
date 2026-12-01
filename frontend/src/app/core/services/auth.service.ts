import { environment } from '../../../environments/environment';
import { computed, inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs';

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  usuarioId: number;
  username: string;
  rol: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly http = inject(HttpClient);

  private readonly respuesta = signal<LoginResponse | null>(null);
  private readonly vencimiento = signal<number>(0);

  readonly username = computed(
    () => this.respuesta()?.username ?? ''
  );

  readonly rol = computed(
    () => this.respuesta()?.rol ?? ''
  );

  readonly usuarioId = computed(
  () => this.respuesta()?.usuarioId ?? null
  );

  login(credenciales: LoginRequest) {
    this.cerrarSesion();

    return this.http.post<LoginResponse>(
      `${environment.apiUrl}/auth/login`,
      credenciales
    ).pipe(
      tap(respuesta => {
        this.vencimiento.set(
          Date.now() + respuesta.expiresIn * 1000
        );

        this.respuesta.set(respuesta);
      })
    );
  }

  obtenerToken(): string | null {
    if (Date.now() >= this.vencimiento()) {
      this.cerrarSesion();
      return null;
    }

    return this.respuesta()?.accessToken ?? null;
  }

  cerrarSesion(): void {
    this.respuesta.set(null);
    this.vencimiento.set(0);
  }
}