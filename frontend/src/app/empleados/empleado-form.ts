import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { mensajeError } from '../core/api';
import { Departamento, Puesto } from '../models/models';
import { DepartamentoService } from '../services/departamento.service';
import { EmpleadoService } from '../services/empleado.service';
import { PuestoService } from '../services/puesto.service';
import { Aviso } from '../shared/aviso';

@Component({
  selector: 'app-empleado-form',
  imports: [ReactiveFormsModule, RouterLink, Aviso],
  template: `
    <h1>{{ id ? 'Editar empleado' : 'Nuevo empleado' }}</h1>
    <app-aviso [texto]="mensaje()" [error]="true" />

    <form [formGroup]="form" (ngSubmit)="guardar()" novalidate>
      <div class="grilla">
        <label>
          Nombre
          <input formControlName="nombre" maxlength="100" />
          @if (invalido('nombre')) {
            <small>El nombre es obligatorio.</small>
          }
        </label>

        <label>
          Apellido
          <input formControlName="apellido" maxlength="100" />
          @if (invalido('apellido')) {
            <small>El apellido es obligatorio.</small>
          }
        </label>

        <label>
          DNI
          <input formControlName="dni" maxlength="8" inputmode="numeric" />
          @if (invalido('dni')) {
            <small>El DNI debe tener 7 u 8 dígitos.</small>
          }
        </label>

        <label>
          Email
          <input type="email" formControlName="email" maxlength="150" />
          @if (invalido('email')) {
            <small>Ingresá un email válido.</small>
          }
        </label>

        <label>
          Teléfono
          <input formControlName="telefono" maxlength="30" />
          @if (invalido('telefono')) {
            <small>El teléfono es obligatorio.</small>
          }
        </label>

        <label>
          Fecha de nacimiento
          <input type="date" formControlName="fechaNacimiento" [max]="hoy" />
          @if (invalido('fechaNacimiento')) {
            <small>La fecha de nacimiento es obligatoria.</small>
          }
        </label>

        <label>
          Fecha de ingreso
          <input type="date" formControlName="fechaIngreso" [max]="hoy" />
          @if (invalido('fechaIngreso')) {
            <small>La fecha de ingreso es obligatoria.</small>
          }
        </label>

        <label>
          Departamento
          <select formControlName="departamentoId">
            <option [ngValue]="null" disabled>Seleccionar...</option>
            @for (d of departamentos(); track d.id) {
              <option [ngValue]="d.id">{{ d.nombre }}</option>
            }
          </select>
          @if (invalido('departamentoId')) {
            <small>Elegí un departamento.</small>
          }
        </label>

        <label>
          Puesto
          <select formControlName="puestoId">
            <option [ngValue]="null" disabled>Seleccionar...</option>
            @for (p of puestos(); track p.id) {
              <option [ngValue]="p.id">{{ p.nombre }} ({{ p.nivel }})</option>
            }
          </select>
          @if (invalido('puestoId')) {
            <small>Elegí un puesto.</small>
          }
        </label>
      </div>

      <div class="acciones">
        <button type="submit" [disabled]="guardando()">
          {{ guardando() ? 'Guardando...' : 'Guardar' }}
        </button>
        <a class="boton secundario" routerLink="/empleados">Cancelar</a>
      </div>
    </form>
  `,
})
export class EmpleadoForm {
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly empleadoService = inject(EmpleadoService);
  private readonly departamentoService = inject(DepartamentoService);
  private readonly puestoService = inject(PuestoService);

  protected readonly id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id')) || null;
  protected readonly hoy = new Date().toISOString().substring(0, 10);
  protected readonly departamentos = signal<Departamento[]>([]);
  protected readonly puestos = signal<Puesto[]>([]);
  protected readonly mensaje = signal<string | null>(null);
  protected readonly guardando = signal(false);

  protected readonly form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    apellido: ['', [Validators.required, Validators.maxLength(100)]],
    dni: ['', [Validators.required, Validators.pattern(/^\d{7,8}$/)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    telefono: ['', [Validators.required, Validators.maxLength(30)]],
    fechaNacimiento: ['', Validators.required],
    fechaIngreso: ['', Validators.required],
    departamentoId: [null as number | null, Validators.required],
    puestoId: [null as number | null, Validators.required],
  });

  constructor() {
    this.departamentoService.listar().subscribe({
      next: (datos) => this.departamentos.set(datos.filter((d) => d.activo)),
      error: (err) => this.mensaje.set(mensajeError(err)),
    });

    this.form.controls.departamentoId.valueChanges.subscribe((departamentoId) => {
      this.form.controls.puestoId.setValue(null);
      this.cargarPuestos(departamentoId);
    });

    if (this.id) {
      this.form.controls.dni.disable();
      this.form.controls.fechaNacimiento.disable();
      this.form.controls.fechaIngreso.disable();
      this.cargarEmpleado(this.id);
    }
  }

  protected invalido(campo: keyof typeof this.form.controls): boolean {
    const control = this.form.controls[campo];
    return control.invalid && (control.touched || control.dirty);
  }

  protected guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const comunes = {
      nombre: v.nombre.trim(),
      apellido: v.apellido.trim(),
      email: v.email.trim(),
      telefono: v.telefono.trim(),
      departamentoId: v.departamentoId!,
      puestoId: v.puestoId!,
    };

    this.guardando.set(true);
    this.mensaje.set(null);
    const peticion = this.id
      ? this.empleadoService.actualizar(this.id, comunes)
      : this.empleadoService.crear({
          ...comunes,
          dni: v.dni.trim(),
          fechaNacimiento: v.fechaNacimiento,
          fechaIngreso: v.fechaIngreso,
        });

    peticion.subscribe({
      next: () => this.router.navigate(['/empleados']),
      error: (err) => {
        this.guardando.set(false);
        this.mensaje.set(mensajeError(err));
      },
    });
  }

  private cargarEmpleado(id: number): void {
    this.empleadoService.obtener(id).subscribe({
      next: (e) => {
        this.cargarPuestos(e.departamentoId, e.puestoId);
        this.form.patchValue(
          { ...e, puestoId: null },
          { emitEvent: false },
        );
      },
      error: (err) => this.mensaje.set(mensajeError(err)),
    });
  }

  private cargarPuestos(departamentoId: number | null, puestoSeleccionado?: number): void {
    if (!departamentoId) {
      this.puestos.set([]);
      return;
    }
    this.puestoService.listar(departamentoId).subscribe({
      next: (datos) => {
        this.puestos.set(datos.filter((p) => p.activo));
        if (puestoSeleccionado) {
          this.form.controls.puestoId.setValue(puestoSeleccionado, { emitEvent: false });
        }
      },
      error: (err) => this.mensaje.set(mensajeError(err)),
    });
  }
}
