import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export type CategoryKind = 'INCOME' | 'EXPENSE';
export interface Category {
  id: number;
  name: string;
  kind: CategoryKind;
}

@Injectable({ providedIn: 'root' })
export class CategoryService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/v1/categories';

  list = () => this.http.get<Category[]>(this.url);
  create = (name: string, kind: CategoryKind) => this.http.post<Category>(this.url, { name, kind });
  rename = (id: number, name: string) => this.http.put<Category>(`${this.url}/${id}`, { name });
  delete = (id: number) => this.http.delete<void>(`${this.url}/${id}`);
}
