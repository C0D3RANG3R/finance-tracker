import { TestBed } from '@angular/core/testing';
import { Table } from './table';

describe('Table', () => {
  it('shows rows, then a hint when there are none', async () => {
    const fixture = TestBed.createComponent(Table<{ id: number; name: string }>);
    fixture.componentRef.setInput('columns', [
      { label: 'Name', value: (r: { name: string }) => r.name },
    ]);
    fixture.componentRef.setInput('rows', [{ id: 1, name: 'Salary' }]);
    await fixture.whenStable();
    expect(fixture.nativeElement.textContent).toContain('Salary');

    fixture.componentRef.setInput('rows', []);
    await fixture.whenStable();
    expect(fixture.nativeElement.textContent).toContain('Nothing here yet');
  });
});
