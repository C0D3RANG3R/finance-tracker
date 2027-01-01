import { HttpErrorResponse, httpResource } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Budget, BudgetService, currentMonth, money } from '../../core/budget.service';
import { Category } from '../../core/category.service';
import { Button } from '../../shared/ui/button';
import { Input } from '../../shared/ui/input';
import { Modal } from '../../shared/ui/modal';
import { ProgressBar } from '../../shared/ui/progress-bar';

@Component({
  selector: 'app-budgets',
  imports: [ReactiveFormsModule, Button, Input, Modal, ProgressBar],
  template: `
    <main class="wide">
      <h1>Budgets</h1>
      <label>Month <input type="month" [value]="month()" (change)="pick($event)" /></label>
      <p><button appButton type="button" (click)="edit(null)">Add budget</button></p>
      @if (error() || budgets.error()) {
        <p class="error" role="alert">{{ error() || 'Could not load budgets.' }}</p>
      }
      @for (b of rows(); track b.id) {
        <section>
          <h2>{{ name(b.categoryId) }}</h2>
          <app-progress-bar [value]="b.spent" [max]="b.limitAmount" [label]="name(b.categoryId)" />
          <p [class.error]="b.exceeded">
            {{ money.format(b.spent) }} of {{ money.format(b.limitAmount) }}
            @if (b.exceeded) { (over budget) }
          </p>
          <button appButton type="button" (click)="edit(b)">Change limit</button>
          <button appButton type="button" (click)="remove(b)">Delete</button>
        </section>
      } @empty {
        <p>No budgets to show for this month.</p>
      }

      <app-modal [heading]="editing() ? 'Change limit' : 'Add budget'" [open]="open()" (closed)="open.set(false)">
        <form [formGroup]="form" (ngSubmit)="save()">
          @if (!editing()) {
            <label>Category
              <select formControlName="categoryId">
                @for (c of expenseCategories(); track c.id) {
                  <option [ngValue]="c.id">{{ c.name }}</option>
                }
              </select>
            </label>
          }
          <app-input label="Monthly limit" type="number" formControlName="limit" />
          @if (formError()) {
            <p class="error" role="alert">{{ formError() }}</p>
          }
          <button appButton type="submit">Save</button>
          <button appButton type="button" (click)="open.set(false)">Cancel</button>
        </form>
      </app-modal>
    </main>
  `,
})
export class Budgets {
  private readonly service = inject(BudgetService);
  protected readonly money = money;
  protected readonly month = signal(currentMonth());
  // Reloads when the month changes and cancels the older request
  protected readonly budgets = httpResource<Budget[]>(() => `/api/v1/budgets?month=${this.month()}`);
  private readonly categories = httpResource<Category[]>(() => '/api/v1/categories');
  protected readonly rows = computed(() => (this.budgets.hasValue() ? this.budgets.value() : []));
  private readonly allCategories = computed(() =>
    this.categories.hasValue() ? this.categories.value() : [],
  );
  protected readonly expenseCategories = computed(() =>
    this.allCategories().filter((c) => c.kind === 'EXPENSE'),
  );
  protected readonly editing = signal<Budget | null>(null);
  protected readonly open = signal(false);
  protected readonly error = signal('');
  protected readonly formError = signal('');
  protected readonly form = inject(FormBuilder).group({
    categoryId: [null as number | null],
    limit: ['', Validators.required],
  });

  protected name(categoryId: number): string {
    return this.allCategories().find((c) => c.id === categoryId)?.name ?? 'Category';
  }

  protected pick(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    if (value) this.month.set(value);
  }

  protected edit(budget: Budget | null): void {
    this.editing.set(budget);
    this.formError.set('');
    this.form.reset({ categoryId: null, limit: budget ? String(budget.limitAmount) : '' });
    this.open.set(true);
  }

  protected save(): void {
    const { categoryId, limit } = this.form.getRawValue();
    const current = this.editing();
    if (!limit || (!current && !categoryId)) {
      this.formError.set('Choose a category and enter a limit.');
      return;
    }
    const request = current
      ? this.service.changeLimit(current.id, Number(limit))
      : this.service.create(categoryId!, this.month(), Number(limit));
    request.subscribe({
      next: () => {
        this.open.set(false);
        this.budgets.reload();
      },
      error: (e: HttpErrorResponse) => this.formError.set(e.error?.detail ?? 'Could not save.'),
    });
  }

  protected remove(budget: Budget): void {
    if (!confirm('Delete this budget?')) return;
    this.service.delete(budget.id).subscribe({
      next: () => this.budgets.reload(),
      error: () => this.error.set('Could not delete.'),
    });
  }
}
