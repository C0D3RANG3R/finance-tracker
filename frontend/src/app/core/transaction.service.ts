import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface Transaction {
  id: number;
  accountId: number;
  categoryId: number;
  amount: number;
  txnDate: string;
  note: string | null;
}
export type TransactionInput = Omit<Transaction, 'id'>;
export interface TransactionPage {
  items: Transaction[];
  page: number;
  size: number;
  totalItems: number;
}
export interface TransactionFilter {
  from: string;
  to: string;
  accountId: number | null;
  categoryId: number | null;
}

@Injectable({ providedIn: 'root' })
export class TransactionService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/v1/transactions';

  list(filter: TransactionFilter, page: number, size = 10) {
    let params = new HttpParams().set('page', page).set('size', size);
    // Send only the filters that have a value
    for (const [key, value] of Object.entries(filter)) {
      if (value) params = params.set(key, value);
    }
    return this.http.get<TransactionPage>(this.url, { params });
  }

  create = (body: TransactionInput) => this.http.post<Transaction>(this.url, body);
  update = (id: number, body: TransactionInput) =>
    this.http.put<Transaction>(`${this.url}/${id}`, body);
  delete = (id: number) => this.http.delete<void>(`${this.url}/${id}`);
}
