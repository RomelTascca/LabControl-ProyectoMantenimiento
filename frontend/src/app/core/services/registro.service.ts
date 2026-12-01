import { environment } from '../../../environments/environment';
import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface RegistroUsuarioRequest {
  nombre: string;
  username: string;
  email: string;
  password: string;
}

export interface RegistroUsuarioResponse {
  id: number;
  nombre: string;
  username: string;
  email: string;
  rol: string;
  activo: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class RegistroService {

  private readonly http = inject(HttpClient);

  registrar(datos: RegistroUsuarioRequest) {
    return this.http.post<RegistroUsuarioResponse>(
      `${environment.apiUrl}/usuarios/registro`,
      datos
    );
  }
}