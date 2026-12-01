import { environment } from '../../../environments/environment';
import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export type Prioridad = 'BAJA' | 'MEDIA' | 'ALTA';

export type EstadoSolicitud =
  | 'PENDIENTE'
  | 'EN_PROCESO'
  | 'FINALIZADA';

export interface Solicitud {
  id: number;
  descripcion: string;
  fechaRegistro: string;
  prioridad: Prioridad;
  estado: EstadoSolicitud;
  equipoId: number;
  solicitanteId: number;
  tecnicoId: number | null;
}

export interface SolicitudRequest {
  descripcion: string;
  prioridad: Prioridad;
  equipoId: number;
  solicitanteId: number;
}

export interface SolicitudUpdateRequest {
  descripcion: string;
  prioridad: Prioridad;
}

export interface Tecnico {
  id: number;
  nombre: string;
  username: string;
}

@Injectable({
  providedIn: 'root'
})
export class SolicitudService {

  private readonly http = inject(HttpClient);

  private readonly url =
    `${environment.apiUrl}/solicitudes`;

  listar() {
    return this.http.get<Solicitud[]>(this.url);
  }

  buscarPorId(id: number) {
    return this.http.get<Solicitud>(`${this.url}/${id}`);
  }

  registrar(datos: SolicitudRequest) {
    return this.http.post<Solicitud>(this.url, datos);
  }

  actualizar(id: number, datos: SolicitudUpdateRequest) {
    return this.http.put<Solicitud>(
      `${this.url}/${id}`,
      datos
    );
  }

  asignarTecnico(id: number, tecnicoId: number) {
    return this.http.patch<Solicitud>(
      `${this.url}/${id}/tecnico`,
      { tecnicoId }
    );
  }

  cambiarEstado(id: number, estado: EstadoSolicitud) {
    return this.http.patch<Solicitud>(
      `${this.url}/${id}/estado`,
      { estado }
    );
  }

  eliminar(id: number) {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  listarTecnicos() {
    return this.http.get<Tecnico[]>(
      `${environment.apiUrl}/usuarios/tecnicos`
    );
  }
}