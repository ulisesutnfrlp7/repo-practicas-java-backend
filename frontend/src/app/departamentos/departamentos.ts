import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { mensajeError } from '../core/api';
import { Departamento } from '../models/models';
import { DepartamentoService } from '../services/departamento.service';
import { Aviso } from '../shared/aviso';

@Component({
  selector: 'app-departamentos',
  imports: [ReactiveFormsModule, Aviso],
  template: `
    <h1>Departamentos</h1>
    <app-aviso [texto]="mensaje()" [error]="esError()" />

    <form class="formulario-inline" [formGroup]="form" (ngSubmit)="crear()" novalidate>
      <label>
        Nombre
        <input formControlName="nombre" maxlength="100" />
      </label>
      <label>
        Descripción
        <input formControlName="descripcion" maxlength="500" />
      </label>
      <button type="submit">Agregar</button>
    </form>

    @if (departamentos().length === 0) {
      <p>No hay departamentos cargados.</p>
    } @else {
      <table>
        <thead>
          <tr>
            <th>Id</th>
            <th>Nombre</th>
            <th>Descripción</th>
            <th>Activo</th>
          </tr>
        </thead>
        <tbody>
          @for (d of departamentos(); track d.id) {
            <tr>
              <td>{{ d.id }}</td>
              <td>{{ d.nombre }}</td>
              <td>{{ d.descripcion }}</td>
              <td>{{ d.activo ? 'Sí' : 'No' }}</td>
            </tr>
          }
        </tbody>
      </table>
    }
  `,
})
export class Departamentos {
  private readonly service = inject(DepartamentoService);

  protected readonly departamentos = signal<Departamento[]>([]);
  protected readonly mensaje = signal<string | null>(null);
  protected readonly esError = signal(false);

  protected readonly form = inject(FormBuilder).nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    descripcion: ['', Validators.maxLength(500)],
  });

  constructor() {
    this.cargar();
  }

  protected crear(): void {
    if (this.form.invalid) {
      this.avisar('El nombre del departamento es obligatorio.', true);
      return;
    }
    this.service.crear(this.form.getRawValue()).subscribe({
      next: () => {
        this.form.reset();
        this.avisar('Departamento creado correctamente.', false);
        this.cargar();
      },
      error: (err) => this.avisar(mensajeError(err), true),
    });
  }

  private cargar(): void {
    this.service.listar().subscribe({
      next: (datos) => this.departamentos.set(datos),
      error: (err) => this.avisar(mensajeError(err), true),
    });
  }

  private avisar(texto: string, error: boolean): void {
    this.mensaje.set(texto);
    this.esError.set(error);
  }
}
