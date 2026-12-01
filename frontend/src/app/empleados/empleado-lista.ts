import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { mensajeError } from '../core/api';
import { ESTADOS, Empleado } from '../models/models';
import { EmpleadoService } from '../services/empleado.service';
import { Aviso } from '../shared/aviso';

@Component({
  selector: 'app-empleado-lista',
  imports: [FormsModule, RouterLink, Aviso],
  template: `
    <div class="encabezado">
      <h1>Empleados</h1>
      <a class="boton" routerLink="/empleados/nuevo">+ Nuevo empleado</a>
    </div>

    <app-aviso [texto]="mensaje()" [error]="esError()" />

    <div class="filtros">
      <input
        type="search"
        placeholder="Buscar por nombre, apellido, DNI o email"
        [ngModel]="texto()"
        (ngModelChange)="texto.set($event)"
      />
      <select [ngModel]="estado()" (ngModelChange)="estado.set($event)">
        <option value="">Todos los estados</option>
        @for (e of estados; track e) {
          <option [value]="e">{{ e }}</option>
        }
      </select>
    </div>

    @if (cargando()) {
      <p>Cargando...</p>
    } @else if (filtrados().length === 0) {
      <p>No hay empleados para mostrar.</p>
    } @else {
      <table>
        <thead>
          <tr>
            <th>Nombre</th>
            <th>DNI</th>
            <th>Email</th>
            <th>Departamento</th>
            <th>Puesto</th>
            <th>Ingreso</th>
            <th>Estado</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          @for (e of filtrados(); track e.id) {
            <tr [class.inactivo]="e.estado === 'INACTIVO'">
              <td>{{ e.apellido }}, {{ e.nombre }}</td>
              <td>{{ e.dni }}</td>
              <td>{{ e.email }}</td>
              <td>{{ e.departamentoNombre }}</td>
              <td>{{ e.puestoNombre }}</td>
              <td>{{ e.fechaIngreso }}</td>
              <td>
                <span class="etiqueta" [class]="'etiqueta ' + e.estado.toLowerCase()">{{
                  e.estado
                }}</span>
              </td>
              <td class="acciones">
                @if (e.estado !== 'INACTIVO') {
                  <a class="boton secundario" [routerLink]="['/empleados', e.id, 'editar']"
                    >Editar</a
                  >
                  <button class="peligro" type="button" (click)="darDeBaja(e)">Dar de baja</button>
                }
              </td>
            </tr>
          }
        </tbody>
      </table>
    }
  `,
})
export class EmpleadoLista {
  private readonly service = inject(EmpleadoService);

  protected readonly estados = ESTADOS;
  protected readonly empleados = signal<Empleado[]>([]);
  protected readonly texto = signal('');
  protected readonly estado = signal('');
  protected readonly cargando = signal(true);
  protected readonly mensaje = signal<string | null>(null);
  protected readonly esError = signal(false);

  protected readonly filtrados = computed(() => {
    const busqueda = this.texto().trim().toLowerCase();
    return this.empleados().filter((e) => {
      const coincideEstado = !this.estado() || e.estado === this.estado();
      const coincideTexto =
        !busqueda ||
        `${e.nombre} ${e.apellido} ${e.dni} ${e.email}`.toLowerCase().includes(busqueda);
      return coincideEstado && coincideTexto;
    });
  });

  constructor() {
    this.cargar();
  }

  protected darDeBaja(empleado: Empleado): void {
    if (!confirm(`¿Dar de baja a ${empleado.nombre} ${empleado.apellido}?`)) {
      return;
    }
    this.service.darDeBaja(empleado.id).subscribe({
      next: () => {
        this.avisar('Empleado dado de baja correctamente.', false);
        this.cargar();
      },
      error: (err) => this.avisar(mensajeError(err), true),
    });
  }

  private cargar(): void {
    this.cargando.set(true);
    this.service.listar().subscribe({
      next: (datos) => {
        this.empleados.set(datos);
        this.cargando.set(false);
      },
      error: (err) => {
        this.cargando.set(false);
        this.avisar(mensajeError(err), true);
      },
    });
  }

  private avisar(texto: string, error: boolean): void {
    this.mensaje.set(texto);
    this.esError.set(error);
  }
}
