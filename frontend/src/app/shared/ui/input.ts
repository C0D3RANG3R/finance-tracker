import { Component, forwardRef, input, signal } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';

@Component({
  selector: 'app-input',
  providers: [{ provide: NG_VALUE_ACCESSOR, useExisting: forwardRef(() => Input), multi: true }],
  template: `
    <label>
      {{ label() }}
      <input
        [type]="type()"
        [attr.autocomplete]="autocomplete()"
        [value]="value()"
        [disabled]="disabled()"
        [attr.aria-invalid]="!!error()"
        (input)="write($event)"
        (blur)="touched()"
      />
    </label>
    @if (error()) {
      <small class="error" role="alert">{{ error() }}</small>
    }
  `,
  styles: `
    :host { display: block; margin-bottom: 1rem; }
    input { display: block; width: 100%; font: inherit; padding: .5rem 0;
      border: 0; border-bottom: 2px solid var(--rule); background: transparent; color: inherit; }
    input:focus { outline: none; border-bottom-color: var(--accent); }
  `,
})
export class Input implements ControlValueAccessor {
  readonly label = input.required<string>();
  readonly type = input('text');
  readonly autocomplete = input<string>();
  readonly error = input<string>();

  protected readonly value = signal('');
  protected readonly disabled = signal(false);
  private changed: (value: string) => void = () => {};
  protected touched: () => void = () => {};

  writeValue(value: string | null): void {
    this.value.set(value ?? '');
  }

  registerOnChange(fn: (value: string) => void): void {
    this.changed = fn;
  }

  registerOnTouched(fn: () => void): void {
    this.touched = fn;
  }

  setDisabledState(disabled: boolean): void {
    this.disabled.set(disabled);
  }

  protected write(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.value.set(value);
    this.changed(value);
  }
}
