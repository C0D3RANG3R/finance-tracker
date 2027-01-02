import { httpResource } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter, map } from 'rxjs';
import { AuthService } from '../../core/auth.service';
import { AlertBell } from '../notifications/alert-bell';

@Component({
  selector: 'app-shell',
  imports: [RouterLink, RouterLinkActive, RouterOutlet, AlertBell],
  template: `
    <header>
      <strong>Finance tracker</strong>
      <div class="crumbs">
        @if (page() !== 'Dashboard') {
          <a routerLink="/" (click)="menu.set(false)">Dashboard</a>
          <span aria-hidden="true">/</span>
        }
        <button type="button" [attr.aria-expanded]="menu()" (click)="menu.set(!menu())">
          {{ page() }} <span aria-hidden="true">▾</span>
        </button>
      </div>
      <app-alert-bell />
      @if (me.hasValue()) {
        <span class="avatar" aria-hidden="true">{{ me.value().email.charAt(0).toUpperCase() }}</span>
        <span class="email">{{ me.value().email }}</span>
      }
      <button class="logout" type="button" (click)="logout()">Log out</button>
    </header>
    <nav [class.open]="menu()" (click)="menu.set(false)">
      <a routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">Dashboard</a>
      <a routerLink="/transactions" routerLinkActive="active">Transactions</a>
      <a routerLink="/budgets" routerLinkActive="active">Budgets</a>
      <a routerLink="/accounts" routerLinkActive="active">Accounts</a>
      <a routerLink="/categories" routerLinkActive="active">Categories</a>
    </nav>
    <div class="content"><router-outlet /></div>
  `,
  styles: `
    :host { display: grid; grid-template-columns: 14rem minmax(0, 1fr);
      grid-template-rows: auto 1fr; min-height: 100vh; }
    header { grid-column: 1 / -1; display: flex; align-items: center; gap: .75rem;
      padding: .6rem 1rem; background: var(--surface); border-bottom: 1px solid var(--rule); }
    strong { font: 400 1.35rem var(--serif); color: var(--accent); }
    app-alert-bell { margin-left: auto; }
    .avatar { display: grid; place-items: center; width: 2.25rem; height: 2.25rem;
      border-radius: 50%; background: var(--cover); color: #e9f3ee; font-weight: 600; }
    .email { font-size: .9rem; color: var(--muted); }
    header button { font: inherit; color: inherit; cursor: pointer; }
    .logout { background: none; border: 1px solid var(--rule); border-radius: 2rem; padding: .35rem .9rem; }
    nav { display: flex; flex-direction: column; gap: .25rem; padding: 1.25rem .75rem;
      background: var(--cover); color: #e9f3ee; }
    nav a { color: inherit; text-decoration: none; padding: .55rem .75rem; border-radius: .4rem; }
    nav a:hover { background: rgb(255 255 255 / 10%); }
    nav a.active { background: #e9f3ee; color: var(--cover); font-weight: 600; }
    .crumbs { display: none; }
    @media (max-width: 46rem) {
      :host { display: block; }
      header { flex-wrap: wrap; gap: .5rem; padding: .5rem .75rem; }
      strong, .email { display: none; }
      .crumbs { display: flex; align-items: center; gap: .25rem; }
      .crumbs button { font-weight: 600; background: none; border: 0; padding: .5rem .25rem; }
      nav { display: none; padding: .5rem; }
      nav.open { display: flex; }
    }
  `,
})
export class Shell {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly me = httpResource<{ email: string }>(() => '/api/v1/me');
  protected readonly menu = signal(false);
  private readonly url = toSignal(
    this.router.events.pipe(
      filter((event) => event instanceof NavigationEnd),
      map((event) => event.urlAfterRedirects),
    ),
    { initialValue: this.router.url },
  );
  // "/budgets" becomes "Budgets"
  protected readonly page = computed(() => {
    const name = this.url().split(/[/?#]/)[1] || 'dashboard';
    return name.charAt(0).toUpperCase() + name.slice(1);
  });

  protected logout(): void {
    this.auth.logout().subscribe(() => this.router.navigateByUrl('/login'));
  }
}
