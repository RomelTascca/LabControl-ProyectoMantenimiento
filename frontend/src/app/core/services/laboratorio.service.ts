import { environment } from '../../../environments/environment';
import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface Laboratorio {
  id: number;
  codigo: string;
  nombre: string;
  ubicacion: string;
}

export interface LaboratorioRequest {
  codigo: string;
  nombre: string;
  ubicacion: string;
}

@Injectable({
  providedIn: 'root'
})
export class LaboratorioService {

  private readonly http = inject(HttpClient);

  private readonly url =
    `${environment.apiUrl}/laboratorios`;

  listar() {
    return this.http.get<Laboratorio[]>(this.url);
  }

  registrar(datos: LaboratorioRequest) {
    return this.http.post<Laboratorio>(this.url, datos);
  }

  actualizar(id: number, datos: LaboratorioRequest) {
    return this.http.put<Laboratorio>(
      `${this.url}/${id}`,
      datos
    );
  }

  eliminar(id: number) {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}