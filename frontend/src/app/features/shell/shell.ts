import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { Button } from '../../shared/ui/button';
import { AlertBell } from '../notifications/alert-bell';

@Component({
  selector: 'app-shell',
  imports: [RouterLink, RouterOutlet, Button, AlertBell],
  template: `
    <nav>
      <a routerLink="/">Dashboard</a>
      <a routerLink="/transactions">Transactions</a>
      <a routerLink="/budgets">Budgets</a>
      <a routerLink="/accounts">Accounts</a>
      <a routerLink="/categories">Categories</a>
      <app-alert-bell />
      <button appButton type="button" (click)="logout()">Log out</button>
    </nav>
    <router-outlet />
  `,
})
export class Shell {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected logout(): void {
    this.auth.logout().subscribe(() => this.router.navigateByUrl('/login'));
  }
}
