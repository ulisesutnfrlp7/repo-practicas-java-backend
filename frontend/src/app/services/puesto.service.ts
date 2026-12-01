import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_URL } from '../core/api';
import { Puesto, PuestoRequest } from '../models/models';

@Injectable({ providedIn: 'root' })
export class PuestoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/puestos`;

  listar(departamentoId?: number): Observable<Puesto[]> {
    const params = departamentoId
      ? new HttpParams().set('departamentoId', departamentoId)
      : new HttpParams();
    return this.http.get<Puesto[]>(this.url, { params });
  }

  crear(datos: PuestoRequest): Observable<Puesto> {
    return this.http.post<Puesto>(this.url, datos);
  }
}
