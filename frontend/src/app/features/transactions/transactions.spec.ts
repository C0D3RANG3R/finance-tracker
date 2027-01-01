import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Transactions } from './transactions';

describe('Transactions', () => {
  it('cancels an older page request when a newer one starts', () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    const component = TestBed.createComponent(Transactions).componentInstance;
    const backend = TestBed.inject(HttpTestingController);
    const page = (n: string) =>
      backend.expectOne(
        (r) => r.url === '/api/v1/transactions' && r.params.get('page') === n,
      );

    component['load'](1);
    component['load'](2);

    expect(page('0').cancelled).toBe(true);
    expect(page('1').cancelled).toBe(true);
    page('2').flush({ items: [], page: 2, size: 10, totalItems: 25 });
    expect(component['result']().page).toBe(2);
  });
});
