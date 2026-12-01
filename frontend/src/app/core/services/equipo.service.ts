import { environment } from '../../../environments/environment';
import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';

export type EstadoEquipo =
  | 'OPERATIVO'
  | 'AVERIADO'
  | 'EN_MANTENIMIENTO';

export interface Equipo {
  id: number;
  codigoPatrimonial: string;
  nombre: string;
  marca: string | null;
  modelo: string | null;
  estado: EstadoEquipo;
  laboratorioId: number;
}

export interface Pagina<T> {
  content: T[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface EquipoRequest {
  codigoPatrimonial: string;
  nombre: string;
  marca: string;
  modelo: string;
  estado: EstadoEquipo;
  laboratorioId: number;
}

@Injectable({
  providedIn: 'root'
})
export class EquipoService {

  private readonly http = inject(HttpClient);

  private readonly url =
    `${environment.apiUrl}/equipos`;

  listar() {
    return this.http.get<Equipo[]>(this.url);
  }

  paginar(page: number, size: number, laboratorioId = 0, busqueda = '', estado = '') {
    let params = new HttpParams().set('page', page).set('size', size).set('busqueda', busqueda);
    if (laboratorioId > 0) params = params.set('laboratorioId', laboratorioId);
    if (estado) params = params.set('estado', estado);
    return this.http.get<Pagina<Equipo>>(`${this.url}/pagina`, { params });
  }

  resumen(laboratorioId = 0) {
    let params = new HttpParams();
    if (laboratorioId > 0) params = params.set('laboratorioId', laboratorioId);
    return this.http.get<{estado: string; total: number}[]>(`${this.url}/resumen`, {params});
  }

  buscarPorId(id: number) {
    return this.http.get<Equipo>(`${this.url}/${id}`);
  }

  listarPorLaboratorio(laboratorioId: number) {
    return this.http.get<Equipo[]>(
      `${this.url}/laboratorio/${laboratorioId}`
    );
  }

  registrar(datos: EquipoRequest) {
    return this.http.post<Equipo>(this.url, datos);
  }

  actualizar(id: number, datos: EquipoRequest) {
    return this.http.put<Equipo>(
      `${this.url}/${id}`,
      datos
    );
  }

  eliminar(id: number) {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}