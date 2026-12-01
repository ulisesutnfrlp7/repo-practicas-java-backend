import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_URL } from '../core/api';
import { Empleado, EmpleadoRequest, EmpleadoUpdateRequest } from '../models/models';

@Injectable({ providedIn: 'root' })
export class EmpleadoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/empleados`;

  listar(): Observable<Empleado[]> {
    return this.http.get<Empleado[]>(this.url);
  }

  obtener(id: number): Observable<Empleado> {
    return this.http.get<Empleado>(`${this.url}/${id}`);
  }

  crear(datos: EmpleadoRequest): Observable<Empleado> {
    return this.http.post<Empleado>(this.url, datos);
  }

  actualizar(id: number, datos: EmpleadoUpdateRequest): Observable<Empleado> {
    return this.http.put<Empleado>(`${this.url}/${id}`, datos);
  }

  darDeBaja(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
