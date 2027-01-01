import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Category, CategoryKind, CategoryService } from '../../core/category.service';
import { Button } from '../../shared/ui/button';
import { Input } from '../../shared/ui/input';
import { Modal } from '../../shared/ui/modal';
import { Column, Table } from '../../shared/ui/table';

@Component({
  selector: 'app-categories',
  imports: [ReactiveFormsModule, Button, Input, Modal, Table],
  template: `
    <main class="wide">
      <h1>Categories</h1>
      <button appButton type="button" (click)="edit(null)">Add category</button>
      @if (error()) {
        <p class="error" role="alert">{{ error() }}</p>
      }
      <app-table [columns]="columns" [rows]="rows()">
        <ng-template let-row>
          <button appButton type="button" (click)="edit(row)">Rename</button>
          <button appButton type="button" (click)="remove(row)">Delete</button>
        </ng-template>
      </app-table>

      <app-modal [heading]="editing() ? 'Rename category' : 'Add category'" [open]="open()" (closed)="open.set(false)">
        <form [formGroup]="form" (ngSubmit)="save()">
          <app-input label="Name" formControlName="name" />
          @if (!editing()) {
            <label>Kind
              <select formControlName="kind">
                <option value="EXPENSE">Expense</option>
                <option value="INCOME">Income</option>
              </select>
            </label>
          }
          @if (formError()) {
            <p class="error" role="alert">{{ formError() }}</p>
          }
          <button appButton type="submit" [disabled]="form.invalid">Save</button>
          <button appButton type="button" (click)="open.set(false)">Cancel</button>
        </form>
      </app-modal>
    </main>
  `,
})
export class Categories {
  private readonly service = inject(CategoryService);
  protected readonly rows = signal<Category[]>([]);
  protected readonly editing = signal<Category | null>(null);
  protected readonly open = signal(false);
  protected readonly error = signal('');
  protected readonly formError = signal('');
  protected readonly columns: Column<Category>[] = [
    { label: 'Name', value: (c) => c.name },
    { label: 'Kind', value: (c) => (c.kind === 'INCOME' ? 'Income' : 'Expense') },
  ];
  protected readonly form = inject(FormBuilder).nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    kind: ['EXPENSE' as CategoryKind],
  });

  constructor() {
    this.load();
  }

  protected edit(category: Category | null): void {
    this.editing.set(category);
    this.formError.set('');
    this.form.reset(category ?? undefined);
    this.open.set(true);
  }

  protected save(): void {
    const { name, kind } = this.form.getRawValue();
    const current = this.editing();
    const request = current
      ? this.service.rename(current.id, name)
      : this.service.create(name, kind);
    request.subscribe({
      next: () => {
        this.open.set(false);
        this.load();
      },
      error: (e: HttpErrorResponse) => this.formError.set(e.error?.detail ?? 'Could not save.'),
    });
  }

  protected remove(category: Category): void {
    if (!confirm(`Delete ${category.name}?`)) return;
    this.service.delete(category.id).subscribe({
      next: () => this.load(),
      error: (e: HttpErrorResponse) => this.error.set(e.error?.detail ?? 'Could not delete.'),
    });
  }

  private load(): void {
    this.error.set('');
    this.service.list().subscribe({
      next: (rows) => this.rows.set(rows),
      error: () => this.error.set('Could not load categories.'),
    });
  }
}
