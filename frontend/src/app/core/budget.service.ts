import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface Budget {
  id: number;
  categoryId: number;
  month: string;
  limitAmount: number;
  spent: number;
  remaining: number;
  exceeded: boolean;
}
export interface Dashboard {
  totalIncome: number;
  totalExpense: number;
  net: number;
  expenseByCategory: { categoryId: number; name: string; total: number }[];
  accounts: { accountId: number; name: string; balance: number }[];
  budgets: Budget[];
}

export const money = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' });
export const currentMonth = () => new Date().toLocaleDateString('en-CA').slice(0, 7);

@Injectable({ providedIn: 'root' })
export class BudgetService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/v1/budgets';

  create = (categoryId: number, month: string, limitAmount: number) =>
    this.http.post<Budget>(this.url, { categoryId, month, limitAmount });
  changeLimit = (id: number, limitAmount: number) =>
    this.http.put<Budget>(`${this.url}/${id}`, { limitAmount });
  delete = (id: number) => this.http.delete<void>(`${this.url}/${id}`);
}
