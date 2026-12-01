import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_URL } from '../core/api';
import { Departamento, DepartamentoRequest } from '../models/models';

@Injectable({ providedIn: 'root' })
export class DepartamentoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/departamentos`;

  listar(): Observable<Departamento[]> {
    return this.http.get<Departamento[]>(this.url);
  }

  crear(datos: DepartamentoRequest): Observable<Departamento> {
    return this.http.post<Departamento>(this.url, datos);
  }
}
