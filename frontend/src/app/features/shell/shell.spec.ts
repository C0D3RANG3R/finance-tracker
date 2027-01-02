import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { Shell } from './shell';

@Component({ template: '' })
class Blank {}

describe('Shell', () => {
  it('shows the current page in the breadcrumb', async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'budgets', component: Blank }]),
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });
    const fixture = TestBed.createComponent(Shell);

    await TestBed.inject(Router).navigateByUrl('/budgets');
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.crumbs button').textContent).toContain('Budgets');
    fixture.destroy();
  });
});
