import { HttpErrorResponse } from '@angular/common/http';

import { ApiError } from '../models/models';

export const API_URL = 'http://localhost:8080/api';

// Convierte el error de HttpClient en un texto para mostrar al usuario
export function mensajeError(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return 'No se pudo conectar con la API. Verificá que Spring Boot esté en ejecución.';
    }
    const cuerpo = err.error as Partial<ApiError> | null;
    if (cuerpo?.mensaje) {
      return cuerpo.detalles?.length
        ? `${cuerpo.mensaje} ${cuerpo.detalles.join(' | ')}`
        : cuerpo.mensaje;
    }
    if (err.status === 404) {
      return 'El recurso solicitado no existe.';
    }
  }
  return 'Ocurrió un error inesperado.';
}
