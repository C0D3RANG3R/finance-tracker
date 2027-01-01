import { httpResource } from '@angular/common/http';
import { Component, computed, signal } from '@angular/core';
import { Dashboard, currentMonth, money } from '../../core/budget.service';
import { ProgressBar } from '../../shared/ui/progress-bar';

@Component({
  selector: 'app-home',
  imports: [ProgressBar],
  template: `
    <main class="wide">
      <h1>Dashboard</h1>
      <label>Month <input type="month" [value]="month()" (change)="pick($event)" /></label>
      @if (summary.error()) {
        <p class="error" role="alert">Could not load the dashboard.</p>
      } @else if (summary.hasValue()) {
        @let d = summary.value();
        <p>Income {{ money.format(d.totalIncome) }} · Expense {{ money.format(d.totalExpense) }} ·
          <strong>Net {{ money.format(d.net) }}</strong></p>

        <h2>Spending by category</h2>
        @for (c of d.expenseByCategory; track c.categoryId) {
          <p>{{ c.name }}: {{ money.format(c.total) }}</p>
          <app-progress-bar [value]="c.total" [max]="largest()" [label]="c.name" />
        } @empty {
          <p>No spending this month.</p>
        }

        <h2>Account balances</h2>
        @for (a of d.accounts; track a.accountId) {
          <p>{{ a.name }}: {{ money.format(a.balance) }}</p>
        } @empty {
          <p>No accounts yet.</p>
        }
      } @else {
        <p>Loading…</p>
      }
    </main>
  `,
})
export class Home {
  protected readonly money = money;
  protected readonly month = signal(currentMonth());
  protected readonly summary = httpResource<Dashboard>(
    () => `/api/v1/dashboard?month=${this.month()}`,
  );
  protected readonly largest = computed(() =>
    this.summary.hasValue()
      ? Math.max(0, ...this.summary.value().expenseByCategory.map((c) => c.total))
      : 0,
  );

  protected pick(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    if (value) this.month.set(value);
  }
}
