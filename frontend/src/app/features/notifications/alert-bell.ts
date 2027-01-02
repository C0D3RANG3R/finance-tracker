import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { EMPTY, catchError, switchMap, timer } from 'rxjs';
import { Notification, NotificationService } from '../../core/notification.service';

@Component({
  selector: 'app-alert-bell',
  imports: [DatePipe],
  template: `
    <button class="trigger" type="button" [attr.aria-expanded]="open()" (click)="open.set(!open())">
      <span [class.ring]="unread() > 0" aria-hidden="true">🔔</span>
      Alerts
      @if (unread() > 0) {
        <span class="badge">{{ unread() }}</span>
      }
    </button>
    @if (open()) {
      <div class="shade" (click)="open.set(false)"></div>
      <aside aria-label="Alerts">
        <header>
          <h2>Alerts</h2>
          <button type="button" (click)="open.set(false)">Close</button>
        </header>
        <ul>
          @for (n of items(); track n.id) {
            <li [class.unread]="!n.read">
              <p>{{ n.message }}</p>
              <small>{{ n.createdAt | date: 'd MMM, h:mm a' }}</small>
              @if (!n.read) {
                <button type="button" (click)="markRead(n)">Mark read</button>
              }
            </li>
          } @empty {
            <li>All quiet. You’ll see an alert here when you go over a budget.</li>
          }
        </ul>
      </aside>
    }
  `,
  styles: `
    button { font: inherit; cursor: pointer; border-radius: 2rem; }
    .trigger { display: flex; align-items: center; gap: .5rem; width: 100%; padding: .55rem .9rem;
      color: inherit; background: var(--surface); border: 1px solid var(--rule); }
    .badge { margin-left: auto; min-width: 1.5rem; padding: 0 .4rem; border-radius: 2rem;
      background: #ffbf47; color: #14261f; font-size: .8rem; font-weight: 700; }
    .ring { display: inline-block; transform-origin: top center; animation: ring 2.4s ease 3; }
    .shade { position: fixed; inset: 0; z-index: 10; background: rgb(0 0 0 / 40%);
      backdrop-filter: blur(3px); }
    aside { position: fixed; inset: .75rem .75rem .75rem auto; z-index: 11; display: flex;
      flex-direction: column; width: min(23rem, calc(100vw - 1.5rem)); padding: 1.25rem;
      color: var(--ink); background: var(--surface); border-radius: 1.25rem;
      box-shadow: 0 2rem 4rem rgb(0 0 0 / 35%); animation: slide .25s ease-out; }
    header { display: flex; justify-content: space-between; align-items: center; }
    h2 { margin: 0; }
    header button, li button { background: none; color: var(--accent); border: 1px solid var(--rule);
      padding: .2rem .8rem; font-size: .875rem; }
    ul { flex: 1; overflow-y: auto; margin: 1rem 0 0; padding: 0; list-style: none; }
    li { margin-bottom: .75rem; padding: .9rem 1rem; border: 1px solid var(--rule);
      border-radius: .9rem; color: var(--muted); }
    li.unread { color: var(--ink); border-color: transparent; border-left: .3rem solid #ffbf47;
      background: color-mix(in srgb, #ffbf47 14%, transparent); }
    li p { margin: 0 0 .25rem; }
    li small { display: block; }
    li button { margin-top: .5rem; }
    @keyframes slide { from { opacity: 0; transform: translateX(2rem); } }
    @keyframes ring {
      0%, 20%, 100% { transform: rotate(0); }
      5% { transform: rotate(16deg); }
      10% { transform: rotate(-12deg); }
      15% { transform: rotate(6deg); }
    }
  `,
  host: { '(document:keydown.escape)': 'open.set(false)' },
})
export class AlertBell {
  private readonly service = inject(NotificationService);
  protected readonly items = signal<Notification[]>([]);
  protected readonly open = signal(false);
  protected readonly unread = computed(() => this.items().filter((n) => !n.read).length);

  constructor() {
    // Check now, then every 15 seconds while the user is logged in
    timer(0, 15_000)
      .pipe(
        // If the service is down, keep the old list and try again next time
        switchMap(() => this.service.list().pipe(catchError(() => EMPTY))),
        takeUntilDestroyed(),
      )
      .subscribe((items) => this.items.set(items));
  }

  protected markRead(notification: Notification): void {
    this.service.markRead(notification.id).subscribe(() =>
      this.items.update((items) =>
        items.map((n) => (n.id === notification.id ? { ...n, read: true } : n)),
      ),
    );
  }
}
