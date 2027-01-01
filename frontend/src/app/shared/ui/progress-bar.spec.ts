import { TestBed } from '@angular/core/testing';
import { ProgressBar } from './progress-bar';

describe('ProgressBar', () => {
  it('caps the width at 100% when over the limit', () => {
    const fixture = TestBed.createComponent(ProgressBar);
    fixture.componentRef.setInput('value', 250);
    fixture.componentRef.setInput('max', 200);
    fixture.componentRef.setInput('label', 'Food');

    expect(fixture.componentInstance.percent()).toBe(100);
  });
});
