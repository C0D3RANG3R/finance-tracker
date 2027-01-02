import { TestBed } from '@angular/core/testing';
import { DonutChart } from './donut-chart';

describe('DonutChart', () => {
  it('groups small categories into Other', () => {
    const fixture = TestBed.createComponent(DonutChart);
    fixture.componentRef.setInput(
      'slices',
      [70, 60, 50, 40, 30, 20, 10].map((total) => ({ name: `c${total}`, total })),
    );

    const legend = fixture.componentInstance.legend();

    expect(legend.length).toBe(6);
    expect(legend[5]).toMatchObject({ name: 'Other', total: 30 });
  });
});
