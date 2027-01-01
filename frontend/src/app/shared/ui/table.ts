import { NgTemplateOutlet } from '@angular/common';
import { Component, TemplateRef, contentChild, input } from '@angular/core';

export interface Column<T> {
  label: string;
  value: (row: T) => string;
}

@Component({
  selector: 'app-table',
  imports: [NgTemplateOutlet],
  template: `
    <table>
      <thead>
        <tr>
          @for (column of columns(); track column.label) {
            <th scope="col">{{ column.label }}</th>
          }
          <th scope="col">Actions</th>
        </tr>
      </thead>
      <tbody>
        @for (row of rows(); track row.id) {
          <tr>
            @for (column of columns(); track column.label) {
              <td>{{ column.value(row) }}</td>
            }
            <td>
              <ng-container *ngTemplateOutlet="actions() ?? null; context: { $implicit: row }" />
            </td>
          </tr>
        } @empty {
          <tr>
            <td [attr.colspan]="columns().length + 1">Nothing here yet. Add your first one.</td>
          </tr>
        }
      </tbody>
    </table>
  `,
  styles: `
    :host { display: block; overflow-x: auto; margin-top: 1rem; }
    table { width: 100%; border-collapse: collapse; }
    th, td { text-align: left; padding: .6rem .5rem; border-bottom: 1px solid var(--rule); }
  `,
})
export class Table<T extends { id: number }> {
  readonly columns = input.required<Column<T>[]>();
  readonly rows = input.required<T[]>();
  protected readonly actions = contentChild(TemplateRef);
}
