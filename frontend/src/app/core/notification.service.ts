import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface Notification {
  id: number;
  message: string;
  createdAt: string;
  read: boolean;
}

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/v1/notifications';

  list = () => this.http.get<Notification[]>(this.url);
  markRead = (id: number) => this.http.patch<void>(`${this.url}/${id}/read`, null);
}
