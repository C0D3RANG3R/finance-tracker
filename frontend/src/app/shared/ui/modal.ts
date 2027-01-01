import { Component, ElementRef, effect, input, output, viewChild } from '@angular/core';

// The native dialog provides focus handling and closes on Escape
@Component({
  selector: 'app-modal',
  template: `
    <dialog #dialog [attr.aria-label]="heading()" (close)="closed.emit()">
      <h2>{{ heading() }}</h2>
      <ng-content />
    </dialog>
  `,
  styles: `
    dialog { width: min(24rem, 92vw); background: var(--paper); color: var(--ink);
      border: 2px solid var(--accent); border-radius: 6px; }
    dialog::backdrop { background: rgb(0 0 0 / 50%); }
  `,
})
export class Modal {
  readonly open = input.required<boolean>();
  readonly heading = input.required<string>();
  readonly closed = output<void>();
  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  constructor() {
    effect(() => {
      const element = this.dialog().nativeElement;
      if (this.open() && !element.open) {
        element.showModal();
      } else if (!this.open() && element.open) {
        element.close();
      }
    });
  }
}
