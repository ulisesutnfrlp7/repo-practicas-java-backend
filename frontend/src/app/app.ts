import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  selector: 'app-root',
  template: `
    <header>
      <span class="marca">RRHH PyME</span>
      <nav>
        <a routerLink="/empleados" routerLinkActive="activo">Empleados</a>
        <a routerLink="/departamentos" routerLinkActive="activo">Departamentos</a>
        <a routerLink="/puestos" routerLinkActive="activo">Puestos</a>
      </nav>
    </header>
    <main>
      <router-outlet />
    </main>
  `,
})
export class App {}
