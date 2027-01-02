import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { AlertBell } from './alert-bell';

describe('AlertBell', () => {
  afterEach(() => vi.useRealTimers());

  it('counts unread alerts and keeps polling after a failure', async () => {
    vi.useFakeTimers();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    const fixture = TestBed.createComponent(AlertBell);
    const backend = TestBed.inject(HttpTestingController);

    await vi.advanceTimersByTimeAsync(0);
    backend.expectOne('/api/v1/notifications').flush(null, { status: 503, statusText: 'Down' });

    await vi.advanceTimersByTimeAsync(15_000);
    backend.expectOne('/api/v1/notifications').flush([
      { id: 1, message: 'Food exceeded', createdAt: '2027-01-02T10:00:00Z', read: false },
    ]);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.badge').textContent.trim()).toBe('1');
    fixture.destroy();
  });
});
