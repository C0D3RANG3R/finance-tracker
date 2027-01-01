import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Account, AccountService, AccountType } from '../../core/account.service';
import { Button } from '../../shared/ui/button';
import { Input } from '../../shared/ui/input';
import { Modal } from '../../shared/ui/modal';
import { Column, Table } from '../../shared/ui/table';

const money = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' });

@Component({
  selector: 'app-accounts',
  imports: [ReactiveFormsModule, Button, Input, Modal, Table],
  template: `
    <main class="wide">
      <h1>Accounts</h1>
      <button appButton type="button" (click)="edit(null)">Add account</button>
      @if (error()) {
        <p class="error" role="alert">{{ error() }}</p>
      }
      <app-table [columns]="columns" [rows]="rows()">
        <ng-template let-row>
          <button appButton type="button" (click)="edit(row)">Edit</button>
          <button appButton type="button" (click)="remove(row)">Delete</button>
        </ng-template>
      </app-table>

      <app-modal [heading]="editing() ? 'Edit account' : 'Add account'" [open]="open()" (closed)="open.set(false)">
        <form [formGroup]="form" (ngSubmit)="save()">
          <app-input label="Name" formControlName="name" />
          <label>Type
            <select formControlName="type">
              <option value="BANK">Bank</option>
              <option value="CASH">Cash</option>
              <option value="CREDIT_CARD">Credit card</option>
              <option value="WALLET">Wallet</option>
            </select>
          </label>
          <app-input label="Opening balance" type="number" formControlName="openingBalance" />
          @if (formError()) {
            <p class="error" role="alert">{{ formError() }}</p>
          }
          <button appButton type="submit" [disabled]="form.invalid">Save</button>
          <button appButton type="button" (click)="open.set(false)">Cancel</button>
        </form>
      </app-modal>
    </main>
  `,
})
export class Accounts {
  private readonly service = inject(AccountService);
  protected readonly rows = signal<Account[]>([]);
  protected readonly editing = signal<Account | null>(null);
  protected readonly open = signal(false);
  protected readonly error = signal('');
  protected readonly formError = signal('');
  protected readonly columns: Column<Account>[] = [
    { label: 'Name', value: (a) => a.name },
    { label: 'Type', value: (a) => a.type.replace('_', ' ') },
    { label: 'Opening balance', value: (a) => money.format(a.openingBalance) },
  ];
  protected readonly form = inject(FormBuilder).nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    type: ['BANK' as AccountType],
    openingBalance: ['0', Validators.required],
  });

  constructor() {
    this.load();
  }

  protected edit(account: Account | null): void {
    this.editing.set(account);
    this.formError.set('');
    this.form.reset(
      account ? { ...account, openingBalance: String(account.openingBalance) } : undefined,
    );
    this.open.set(true);
  }

  protected save(): void {
    const value = this.form.getRawValue();
    const body = { ...value, openingBalance: Number(value.openingBalance) };
    const current = this.editing();
    const request = current ? this.service.update(current.id, body) : this.service.create(body);
    request.subscribe({
      next: () => {
        this.open.set(false);
        this.load();
      },
      error: (e: HttpErrorResponse) => this.formError.set(e.error?.detail ?? 'Could not save.'),
    });
  }

  protected remove(account: Account): void {
    if (!confirm(`Delete ${account.name}?`)) return;
    this.service.delete(account.id).subscribe({
      next: () => this.load(),
      error: (e: HttpErrorResponse) => this.error.set(e.error?.detail ?? 'Could not delete.'),
    });
  }

  private load(): void {
    this.error.set('');
    this.service.list().subscribe({
      next: (rows) => this.rows.set(rows),
      error: () => this.error.set('Could not load accounts.'),
    });
  }
}
