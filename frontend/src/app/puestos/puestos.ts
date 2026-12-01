import { Component, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';

import { mensajeError } from '../core/api';
import { Departamento, NIVELES, Puesto } from '../models/models';
import { DepartamentoService } from '../services/departamento.service';
import { PuestoService } from '../services/puesto.service';
import { Aviso } from '../shared/aviso';

@Component({
  selector: 'app-puestos',
  imports: [ReactiveFormsModule, FormsModule, Aviso],
  template: `
    <h1>Puestos</h1>
    <app-aviso [texto]="mensaje()" [error]="esError()" />

    <form class="formulario-inline" [formGroup]="form" (ngSubmit)="crear()" novalidate>
      <label>
        Nombre
        <input formControlName="nombre" maxlength="100" />
      </label>
      <label>
        Nivel
        <select formControlName="nivel">
          @for (n of niveles; track n) {
            <option [value]="n">{{ n }}</option>
          }
        </select>
      </label>
      <label>
        Departamento
        <select formControlName="departamentoId">
          <option [ngValue]="null" disabled>Seleccionar...</option>
          @for (d of departamentos(); track d.id) {
            <option [ngValue]="d.id">{{ d.nombre }}</option>
          }
        </select>
      </label>
      <label>
        Descripción
        <input formControlName="descripcion" maxlength="500" />
      </label>
      <button type="submit">Agregar</button>
    </form>

    <div class="filtros">
      <select [ngModel]="filtro()" (ngModelChange)="filtrar($event)">
        <option [ngValue]="null">Todos los departamentos</option>
        @for (d of departamentos(); track d.id) {
          <option [ngValue]="d.id">{{ d.nombre }}</option>
        }
      </select>
    </div>

    @if (puestos().length === 0) {
      <p>No hay puestos para mostrar.</p>
    } @else {
      <table>
        <thead>
          <tr>
            <th>Id</th>
            <th>Nombre</th>
            <th>Nivel</th>
            <th>Departamento</th>
            <th>Descripción</th>
          </tr>
        </thead>
        <tbody>
          @for (p of puestos(); track p.id) {
            <tr>
              <td>{{ p.id }}</td>
              <td>{{ p.nombre }}</td>
              <td>{{ p.nivel }}</td>
              <td>{{ p.departamentoNombre }}</td>
              <td>{{ p.descripcion }}</td>
            </tr>
          }
        </tbody>
      </table>
    }
  `,
})
export class Puestos {
  private readonly puestoService = inject(PuestoService);
  private readonly departamentoService = inject(DepartamentoService);

  protected readonly niveles = NIVELES;
  protected readonly puestos = signal<Puesto[]>([]);
  protected readonly departamentos = signal<Departamento[]>([]);
  protected readonly filtro = signal<number | null>(null);
  protected readonly mensaje = signal<string | null>(null);
  protected readonly esError = signal(false);

  protected readonly form = inject(FormBuilder).group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    nivel: [NIVELES[0], Validators.required],
    departamentoId: [null as number | null, Validators.required],
    descripcion: ['', Validators.maxLength(500)],
  });

  constructor() {
    this.departamentoService.listar().subscribe({
      next: (datos) => this.departamentos.set(datos.filter((d) => d.activo)),
      error: (err) => this.avisar(mensajeError(err), true),
    });
    this.cargar();
  }

  protected filtrar(departamentoId: number | null): void {
    this.filtro.set(departamentoId);
    this.cargar();
  }

  protected crear(): void {
    if (this.form.invalid) {
      this.avisar('Completá nombre, nivel y departamento.', true);
      return;
    }
    const v = this.form.getRawValue();
    this.puestoService
      .crear({
        nombre: (v.nombre ?? '').trim(),
        nivel: v.nivel ?? NIVELES[0],
        departamentoId: v.departamentoId!,
        descripcion: (v.descripcion ?? '').trim(),
      })
      .subscribe({
        next: () => {
          this.form.reset({ nivel: NIVELES[0], departamentoId: null });
          this.avisar('Puesto creado correctamente.', false);
          this.cargar();
        },
        error: (err) => this.avisar(mensajeError(err), true),
      });
  }

  private cargar(): void {
    this.puestoService.listar(this.filtro() ?? undefined).subscribe({
      next: (datos) => this.puestos.set(datos),
      error: (err) => this.avisar(mensajeError(err), true),
    });
  }

  private avisar(texto: string, error: boolean): void {
    this.mensaje.set(texto);
    this.esError.set(error);
  }
}
