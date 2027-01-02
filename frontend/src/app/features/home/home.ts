import { httpResource } from '@angular/common/http';
import { Component, signal } from '@angular/core';
import { Dashboard, currentMonth, money } from '../../core/budget.service';
import { DonutChart } from '../../shared/ui/donut-chart';

@Component({
  selector: 'app-home',
  imports: [DonutChart],
  template: `
    <main class="wide">
      <h1>Dashboard</h1>
      <label>Month <input type="month" [value]="month()" (change)="pick($event)" /></label>
      @if (summary.error()) {
        <p class="error" role="alert">Could not load the dashboard.</p>
      } @else if (summary.hasValue()) {
        @let d = summary.value();
        <div class="passbook">
          <div>Net this month<b>{{ money.format(d.net) }}</b></div>
          <div>Income<span>{{ money.format(d.totalIncome) }}</span></div>
          <div>Expense<span>{{ money.format(d.totalExpense) }}</span></div>
        </div>

        <div class="columns">
          <section>
            <h2>Spending by category</h2>
            @if (d.expenseByCategory.length) {
              <app-donut-chart [slices]="d.expenseByCategory" />
            } @else {
              <p>No spending this month. Add a transaction to see it here.</p>
            }
          </section>
          <section>
            <h2>Account balances</h2>
            @for (a of d.accounts; track a.accountId) {
              <p class="line ruled"><span>{{ a.name }}</span><span>{{ money.format(a.balance) }}</span></p>
            } @empty {
              <p>No accounts yet. Add one under Accounts.</p>
            }
          </section>
        </div>
      } @else {
        <p>Loading…</p>
      }
    </main>
  `,
  styles: `
    .passbook { display: grid; grid-template-columns: 2fr 1fr 1fr; gap: 1.5rem; align-items: end;
      padding: 1.5rem; margin-bottom: 1.25rem; border-radius: .75rem; color: #e9f3ee;
      background: repeating-linear-gradient(transparent 0 1.9rem, rgb(255 255 255 / 8%) 1.9rem 2rem),
        var(--cover); }
    .passbook b, .passbook span { display: block; font-family: var(--serif); font-weight: 400; }
    .passbook b { font-size: 2.75rem; }
    .passbook span { font-size: 1.4rem; }
    .columns { display: grid; grid-template-columns: repeat(auto-fit, minmax(18rem, 1fr)); gap: 1.25rem; }
    section { background: var(--surface); border: 1px solid var(--rule); border-radius: .75rem;
      padding: 1.25rem; }
    .line { display: flex; justify-content: space-between; gap: 1rem; margin: .75rem 0 .25rem; }
    .ruled { border-bottom: 1px solid var(--rule); padding-bottom: .5rem; }
    @media (max-width: 40rem) {
      .passbook { grid-template-columns: 1fr; }
      .passbook b { font-size: 2.1rem; }
    }
  `,
})
export class Home {
  protected readonly money = money;
  protected readonly month = signal(currentMonth());
  protected readonly summary = httpResource<Dashboard>(
    () => `/api/v1/dashboard?month=${this.month()}`,
  );
  protected pick(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    if (value) this.month.set(value);
  }
}
