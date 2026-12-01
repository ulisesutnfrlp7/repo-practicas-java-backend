import { Routes } from '@angular/router';

import { Departamentos } from './departamentos/departamentos';
import { EmpleadoForm } from './empleados/empleado-form';
import { EmpleadoLista } from './empleados/empleado-lista';
import { Puestos } from './puestos/puestos';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'empleados' },
  { path: 'empleados', component: EmpleadoLista },
  { path: 'empleados/nuevo', component: EmpleadoForm },
  { path: 'empleados/:id/editar', component: EmpleadoForm },
  { path: 'departamentos', component: Departamentos },
  { path: 'puestos', component: Puestos },
  { path: '**', redirectTo: 'empleados' },
];
