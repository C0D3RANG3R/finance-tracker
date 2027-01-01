import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export type AccountType = 'BANK' | 'CASH' | 'CREDIT_CARD' | 'WALLET';
export interface Account {
  id: number;
  name: string;
  type: AccountType;
  openingBalance: number;
}
export type AccountInput = Omit<Account, 'id'>;

@Injectable({ providedIn: 'root' })
export class AccountService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/v1/accounts';

  list = () => this.http.get<Account[]>(this.url);
  create = (body: AccountInput) => this.http.post<Account>(this.url, body);
  update = (id: number, body: AccountInput) => this.http.put<Account>(`${this.url}/${id}`, body);
  delete = (id: number) => this.http.delete<void>(`${this.url}/${id}`);
}
