import { Component, computed, input } from '@angular/core';
import { money } from '../../core/budget.service';

export interface Slice {
  name: string;
  total: number;
}

const COLOURS = ['#2f9e76', '#e0a100', '#4c7fd6', '#c65b7c', '#8a6fd1', '#7d8f86'];

@Component({
  selector: 'app-donut-chart',
  template: `
    <div class="ring" aria-hidden="true" [style.background]="gradient()">
      <div class="hole">{{ money.format(sum()) }}</div>
    </div>
    <ul>
      @for (item of legend(); track item.name) {
        <li>
          <i [style.background]="item.colour"></i>
          <span>{{ item.name }}</span>
          <span>{{ money.format(item.total) }}</span>
        </li>
      }
    </ul>
  `,
  styles: `
    :host { display: flex; flex-wrap: wrap; gap: 1.5rem; align-items: center; }
    .ring { width: 11rem; aspect-ratio: 1; border-radius: 50%; display: grid; place-items: center; }
    .hole { width: 72%; aspect-ratio: 1; border-radius: 50%; display: grid; place-items: center;
      background: var(--surface); font: 1.05rem var(--serif); }
    ul { flex: 1; min-width: 11rem; margin: 0; padding: 0; list-style: none; }
    li { display: grid; grid-template-columns: .75rem 1fr auto; gap: .6rem; align-items: center;
      padding: .35rem 0; }
    i { height: .75rem; border-radius: 50%; }
  `,
})
export class DonutChart {
  readonly slices = input.required<Slice[]>();
  protected readonly money = money;
  protected readonly sum = computed(() => this.slices().reduce((total, s) => total + s.total, 0));

  // Largest five get their own colour; the rest are grouped
  readonly legend = computed(() => {
    const all = this.slices();
    const shown =
      all.length > 6
        ? [...all.slice(0, 5), { name: 'Other', total: all.slice(5).reduce((t, s) => t + s.total, 0) }]
        : all;
    return shown.map((s, i) => ({ name: s.name, total: s.total, colour: COLOURS[i] }));
  });

  protected readonly gradient = computed(() => {
    let end = 0;
    const stops = this.legend().map((item) => {
      const start = end;
      end += (item.total / this.sum()) * 100;
      return `${item.colour} ${start}% ${end}%`;
    });
    return `conic-gradient(${stops.join(', ')})`;
  });
}
