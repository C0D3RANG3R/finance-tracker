import { httpResource } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { Button } from '../../shared/ui/button';

@Component({
  selector: 'app-home',
  imports: [Button],
  template: `
    <main>
      <h1>Finance tracker</h1>
      @if (me.hasValue()) {
        <p>Signed in as {{ me.value().email }}</p>
      } @else if (me.error()) {
        <p class="error">Could not load your profile. Reload the page.</p>
      }
      <button appButton type="button" (click)="logout()">Log out</button>
    </main>
  `,
})
export class Home {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly me = httpResource<{ email: string }>(() => '/api/v1/me');

  protected logout(): void {
    this.auth.logout().subscribe(() => this.router.navigateByUrl('/login'));
  }
}
