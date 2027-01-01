import { Component, computed, input } from '@angular/core';

@Component({
  selector: 'app-progress-bar',
  template: `
    <div class="track" role="progressbar" [attr.aria-label]="label()" aria-valuemin="0"
      [attr.aria-valuemax]="max()" [attr.aria-valuenow]="value()">
      <div class="fill" [class.over]="over()" [style.width.%]="percent()"></div>
    </div>
  `,
  styles: `
    .track { height: .6rem; background: var(--rule); border-radius: 3px; overflow: hidden; }
    .fill { height: 100%; background: var(--accent); }
    .fill.over { background: var(--error); }
  `,
})
export class ProgressBar {
  readonly value = input.required<number>();
  readonly max = input.required<number>();
  readonly label = input.required<string>();
  readonly percent = computed(() =>
    this.max() > 0 ? Math.min(100, Math.max(0, (this.value() / this.max()) * 100)) : 0,
  );
  protected readonly over = computed(() => this.value() > this.max());
}
