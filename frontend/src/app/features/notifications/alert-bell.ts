import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { EMPTY, catchError, switchMap, timer } from 'rxjs';
import { Notification, NotificationService } from '../../core/notification.service';
import { Button } from '../../shared/ui/button';

@Component({
  selector: 'app-alert-bell',
  imports: [Button, DatePipe],
  template: `
    <button appButton type="button" [attr.aria-expanded]="open()" (click)="open.set(!open())">
      🔔 Alerts
      @if (unread() > 0) {
        <span>({{ unread() }})</span>
      }
    </button>
    @if (open()) {
      <ul>
        @for (n of items(); track n.id) {
          <li [class.unread]="!n.read">
            {{ n.message }} <small>{{ n.createdAt | date: 'd MMM, h:mm a' }}</small>
            @if (!n.read) {
              <button type="button" (click)="markRead(n)">Mark read</button>
            }
          </li>
        } @empty {
          <li>No alerts yet.</li>
        }
      </ul>
    }
  `,
  styles: `
    :host { position: relative; }
    ul { position: absolute; left: 0; z-index: 1; width: min(20rem, 80vw); max-height: 20rem;
      overflow-y: auto; margin: .25rem 0; padding: 0; list-style: none;
      background: var(--paper); border: 2px solid var(--accent); border-radius: 6px; }
    li { padding: .6rem; border-bottom: 1px solid var(--rule); }
    li.unread { font-weight: 600; }
  `,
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
