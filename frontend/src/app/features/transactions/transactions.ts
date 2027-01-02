import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { EMPTY, Subject, catchError, forkJoin, switchMap } from 'rxjs';
import { Account, AccountService } from '../../core/account.service';
import { Category, CategoryService } from '../../core/category.service';
import {
  Transaction,
  TransactionFilter,
  TransactionPage,
  TransactionService,
} from '../../core/transaction.service';
import { Button } from '../../shared/ui/button';
import { Input } from '../../shared/ui/input';
import { Modal } from '../../shared/ui/modal';
import { Column, Table } from '../../shared/ui/table';

const money = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' });
// en-CA formats as yyyy-mm-dd, in local time
const today = () => new Date().toLocaleDateString('en-CA');
const noFilter: TransactionFilter = { from: '', to: '', accountId: null, categoryId: null };

@Component({
  selector: 'app-transactions',
  imports: [ReactiveFormsModule, Button, Input, Modal, Table],
  template: `
    <main class="wide">
      <h1>Transactions</h1>

      <form class="filters" [formGroup]="filters" (ngSubmit)="apply()">
        <app-input label="From" type="date" formControlName="from" />
        <app-input label="To" type="date" formControlName="to" />
        <label>Account
          <select formControlName="accountId">
            <option [ngValue]="null">All</option>
            @for (a of accounts(); track a.id) {
              <option [ngValue]="a.id">{{ a.name }}</option>
            }
          </select>
        </label>
        <label>Category
          <select formControlName="categoryId">
            <option [ngValue]="null">All</option>
            @for (c of categories(); track c.id) {
              <option [ngValue]="c.id">{{ c.name }}</option>
            }
          </select>
        </label>
        <button appButton type="submit">Filter</button>
      </form>

      <p><button appButton type="button" (click)="edit(null)">Add transaction</button></p>
      @if (error()) {
        <p class="error" role="alert">{{ error() }}</p>
      }
      <app-table [columns]="columns" [rows]="result().items">
        <ng-template let-row>
          <button appButton type="button" (click)="edit(row)">Edit</button>
          <button appButton type="button" (click)="remove(row)">Delete</button>
        </ng-template>
      </app-table>

      <p>
        <button appButton type="button" [disabled]="result().page === 0" (click)="load(result().page - 1)">Previous</button>
        Page {{ result().page + 1 }} of {{ pages() }}
        <button appButton type="button" [disabled]="result().page + 1 >= pages()" (click)="load(result().page + 1)">Next</button>
      </p>

      <app-modal [heading]="editing() ? 'Edit transaction' : 'Add transaction'" [open]="open()" (closed)="open.set(false)">
        <form [formGroup]="form" (ngSubmit)="save()">
          <label>Account
            <select formControlName="accountId">
              @for (a of accounts(); track a.id) {
                <option [ngValue]="a.id">{{ a.name }}</option>
              }
            </select>
          </label>
          <label>Category
            <select formControlName="categoryId">
              @for (c of categories(); track c.id) {
                <option [ngValue]="c.id">{{ c.name }} ({{ c.kind === 'INCOME' ? 'income' : 'expense' }})</option>
              }
            </select>
          </label>
          <app-input label="Amount" type="number" formControlName="amount" />
          <app-input label="Date" type="date" formControlName="txnDate" />
          <app-input label="Note" formControlName="note" />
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
export class Transactions {
  private readonly service = inject(TransactionService);
  private readonly fb = inject(FormBuilder);

  protected readonly accounts = signal<Account[]>([]);
  protected readonly categories = signal<Category[]>([]);
  protected readonly result = signal<TransactionPage>({ items: [], page: 0, size: 10, totalItems: 0 });
  protected readonly pages = computed(() =>
    Math.max(1, Math.ceil(this.result().totalItems / this.result().size)),
  );
  protected readonly editing = signal<Transaction | null>(null);
  protected readonly open = signal(false);
  protected readonly error = signal('');
  protected readonly formError = signal('');
  private applied = noFilter;
  private readonly pageRequests = new Subject<number>();

  protected readonly columns: Column<Transaction>[] = [
    { label: 'Date', value: (t) => t.txnDate },
    { label: 'Account', value: (t) => this.accounts().find((a) => a.id === t.accountId)?.name ?? '' },
    { label: 'Category', value: (t) => this.categories().find((c) => c.id === t.categoryId)?.name ?? '' },
    { label: 'Amount', value: (t) => money.format(t.amount) },
    { label: 'Note', value: (t) => t.note ?? '' },
  ];
  protected readonly filters = this.fb.group(noFilter);
  protected readonly form = this.fb.group({
    accountId: [null as number | null, Validators.required],
    categoryId: [null as number | null, Validators.required],
    amount: ['', Validators.required],
    txnDate: [today(), Validators.required],
    note: ['', Validators.maxLength(255)],
  });

  constructor() {
    this.pageRequests
      .pipe(
        // switchMap cancels the previous request, so an old page can't overwrite a newer one
        switchMap((page) =>
          this.service.list(this.applied, page).pipe(
            // Inner catchError keeps the outer stream alive after a failure
            catchError(() => {
              this.error.set('Could not load transactions.');
              return EMPTY;
            }),
          ),
        ),
        takeUntilDestroyed(),
      )
      .subscribe((result) => this.result.set(result));

    forkJoin([inject(AccountService).list(), inject(CategoryService).list()]).subscribe({
      next: ([accounts, categories]) => {
        this.accounts.set(accounts);
        this.categories.set(categories);
      },
      error: () => this.error.set('Could not load accounts and categories.'),
    });
    this.load(0);
  }

  protected apply(): void {
    this.applied = this.filters.getRawValue() as TransactionFilter;
    this.load(0);
  }

  protected load(page: number): void {
    this.error.set('');
    this.pageRequests.next(page);
  }

  protected edit(txn: Transaction | null): void {
    this.editing.set(txn);
    this.formError.set('');
    this.form.reset(
      txn
        ? { ...txn, amount: String(txn.amount), note: txn.note ?? '' }
        : { amount: '', txnDate: today(), note: '' },
    );
    this.open.set(true);
  }

  protected save(): void {
    const value = this.form.getRawValue();
    const body = {
      accountId: value.accountId!,
      categoryId: value.categoryId!,
      amount: Number(value.amount),
      txnDate: value.txnDate!,
      note: value.note || null,
    };
    const current = this.editing();
    const request = current ? this.service.update(current.id, body) : this.service.create(body);
    request.subscribe({
      next: () => {
        this.open.set(false);
        this.load(current ? this.result().page : 0);
      },
      error: (e: HttpErrorResponse) => this.formError.set(e.error?.detail ?? 'Could not save.'),
    });
  }

  protected remove(txn: Transaction): void {
    if (!confirm('Delete this transaction?')) return;
    this.service.delete(txn.id).subscribe({
      // Step back if that was the only row on the last page
      next: () => this.load(this.result().items.length === 1 ? Math.max(0, this.result().page - 1) : this.result().page),
      error: () => this.error.set('Could not delete.'),
    });
  }
}
