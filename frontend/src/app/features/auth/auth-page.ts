import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, input, linkedSignal, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { Button } from '../../shared/ui/button';
import { Input } from '../../shared/ui/input';

@Component({
  selector: 'app-auth-page',
  imports: [ReactiveFormsModule, RouterLink, Button, Input],
  template: `
    <main>
      <h1>{{ title() }}</h1>
      <form [formGroup]="form" (ngSubmit)="submit()">
        <app-input label="Email" type="email" autocomplete="email" formControlName="email" />
        <app-input
          [label]="isRegister() ? 'Password (12 characters or more)' : 'Password'"
          type="password"
          [autocomplete]="isRegister() ? 'new-password' : 'current-password'"
          formControlName="password"
        />
        @if (error()) {
          <p class="error" role="alert">{{ error() }}</p>
        }
        <button appButton type="submit" [disabled]="busy()">{{ title() }}</button>
      </form>
      <p>
        @if (isRegister()) {
          <a routerLink="/login">I already have an account</a>
        } @else {
          <a routerLink="/register">Create an account</a>
        }
      </p>
    </main>
  `,
})
export class AuthPage {
  readonly mode = input<'login' | 'register'>('login');
  protected readonly isRegister = computed(() => this.mode() === 'register');
  protected readonly title = computed(() => (this.isRegister() ? 'Create account' : 'Log in'));
  // Both reset when the mode changes
  protected readonly error = linkedSignal({ source: this.mode, computation: () => '' });
  protected readonly busy = signal(false);

  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly form = inject(FormBuilder).nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });

  protected submit(): void {
    const { email, password } = this.form.getRawValue();
    if (this.form.invalid || (this.isRegister() && password.length < 12)) {
      this.error.set('Enter a valid email and password.');
      return;
    }
    this.busy.set(true);
    const request = this.isRegister()
      ? this.auth.register(email, password)
      : this.auth.login(email, password);
    request.subscribe({
      next: () => this.router.navigateByUrl('/'),
      error: (response: HttpErrorResponse) => {
        this.busy.set(false);
        this.error.set(response.error?.detail ?? 'Could not reach the server. Try again.');
      },
    });
  }
}
