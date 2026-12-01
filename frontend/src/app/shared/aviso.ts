import { Component, input } from '@angular/core';

@Component({
  selector: 'app-aviso',
  template: `
    @if (texto()) {
      <div class="aviso" [class.error]="error()" role="alert">{{ texto() }}</div>
    }
  `,
})
export class Aviso {
  readonly texto = input<string | null>(null);
  readonly error = input(false);
}
