import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, finalize, map, shareReplay, switchMap, tap } from 'rxjs';

interface TokenResponse {
  accessToken: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  // Held in memory only, never in localStorage
  private readonly accessToken = signal<string | null>(null);
  private refreshing?: Observable<string>;

  readonly token = this.accessToken.asReadonly();
  readonly isLoggedIn = computed(() => this.accessToken() !== null);

  login(email: string, password: string): Observable<string> {
    return this.store(this.http.post<TokenResponse>('/api/v1/auth/login', { email, password }));
  }

  register(email: string, password: string): Observable<string> {
    return this.http
      .post('/api/v1/auth/register', { email, password })
      .pipe(switchMap(() => this.login(email, password)));
  }

  // Concurrent callers share one request, because a refresh token works only once
  refresh(): Observable<string> {
    this.refreshing ??= this.store(this.http.post<TokenResponse>('/api/v1/auth/refresh', {})).pipe(
      finalize(() => (this.refreshing = undefined)),
      shareReplay(1),
    );
    return this.refreshing;
  }

  logout(): Observable<unknown> {
    return this.http.post('/api/v1/auth/logout', {}).pipe(tap(() => this.clear()));
  }

  clear(): void {
    this.accessToken.set(null);
  }

  private store(request: Observable<TokenResponse>): Observable<string> {
    return request.pipe(
      map((response) => response.accessToken),
      tap((token) => this.accessToken.set(token)),
    );
  }
}
