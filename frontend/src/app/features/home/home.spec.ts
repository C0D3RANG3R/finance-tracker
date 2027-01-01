import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { currentMonth } from '../../core/budget.service';
import { Home } from './home';

describe('Home', () => {
  it('shows the totals for the current month', async () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    const fixture = TestBed.createComponent(Home);
    TestBed.tick();

    TestBed.inject(HttpTestingController)
      .expectOne(`/api/v1/dashboard?month=${currentMonth()}`)
      .flush({ totalIncome: 1000, totalExpense: 300, net: 700,
        expenseByCategory: [], accounts: [], budgets: [] });
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('700.00');
  });
});
