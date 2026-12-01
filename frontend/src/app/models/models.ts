export type EstadoEmpleado = 'ACTIVO' | 'LICENCIA' | 'SUSPENDIDO' | 'INACTIVO';

export const ESTADOS: EstadoEmpleado[] = ['ACTIVO', 'LICENCIA', 'SUSPENDIDO', 'INACTIVO'];
export const NIVELES = ['Junior', 'Semi-Senior', 'Senior'];

export interface Departamento {
  id: number;
  nombre: string;
  descripcion: string | null;
  activo: boolean;
}

export interface DepartamentoRequest {
  nombre: string;
  descripcion: string;
}

export interface Puesto {
  id: number;
  nombre: string;
  descripcion: string | null;
  nivel: string;
  departamentoId: number;
  departamentoNombre: string;
  activo: boolean;
}

export interface PuestoRequest {
  nombre: string;
  descripcion: string;
  nivel: string;
  departamentoId: number;
}

export interface Empleado {
  id: number;
  nombre: string;
  apellido: string;
  dni: string;
  email: string;
  telefono: string;
  fechaNacimiento: string;
  fechaIngreso: string;
  fechaEgreso: string | null;
  estado: EstadoEmpleado;
  departamentoId: number;
  departamentoNombre: string;
  puestoId: number;
  puestoNombre: string;
}

export interface EmpleadoUpdateRequest {
  nombre: string;
  apellido: string;
  email: string;
  telefono: string;
  departamentoId: number;
  puestoId: number;
}

export interface EmpleadoRequest extends EmpleadoUpdateRequest {
  dni: string;
  fechaNacimiento: string;
  fechaIngreso: string;
}

export interface ApiError {
  mensaje: string;
  detalles: string[];
}
