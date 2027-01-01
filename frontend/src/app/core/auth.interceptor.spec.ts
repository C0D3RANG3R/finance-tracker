import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { authInterceptor } from './auth.interceptor';

describe('authInterceptor', () => {
  it('refreshes once for two 401s and retries both', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(withInterceptors([authInterceptor])), provideHttpClientTesting()],
    });
    const http = TestBed.inject(HttpClient);
    const backend = TestBed.inject(HttpTestingController);

    http.get('/api/v1/a').subscribe();
    http.get('/api/v1/b').subscribe();
    for (const url of ['/api/v1/a', '/api/v1/b']) {
      backend.expectOne(url).flush(null, { status: 401, statusText: 'Unauthorized' });
    }
    backend.expectOne('/api/v1/auth/refresh').flush({ accessToken: 'new-token' });

    for (const url of ['/api/v1/a', '/api/v1/b']) {
      const retry = backend.expectOne(url);
      expect(retry.request.headers.get('Authorization')).toBe('Bearer new-token');
      retry.flush({});
    }
    backend.verify();
  });
});
