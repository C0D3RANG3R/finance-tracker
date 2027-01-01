import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { TransactionService } from './transaction.service';

describe('TransactionService', () => {
  it('sends only the filters that are set', () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    const backend = TestBed.inject(HttpTestingController);

    TestBed.inject(TransactionService)
      .list({ from: '2027-01-01', to: '', accountId: 3, categoryId: null }, 2)
      .subscribe();

    backend.expectOne('/api/v1/transactions?page=2&size=10&from=2027-01-01&accountId=3');
    backend.verify();
  });
});
