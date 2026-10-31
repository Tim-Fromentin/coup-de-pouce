import { TestBed } from '@angular/core/testing';
import { ReservationSteps } from './reservation-steps';

describe('ReservationSteps', () => {
  it('colore les étapes faites et en cours, pas les suivantes', async () => {
    const fixture = TestBed.createComponent(ReservationSteps);
    fixture.componentRef.setInput('current', 2);
    await fixture.whenStable();

    const page = fixture.nativeElement as HTMLElement;
    const bars = Array.from(page.querySelectorAll('span'));

    expect(page.textContent).toContain('Étape 2 sur 5');
    expect(bars).toHaveLength(5);
    expect(bars.filter((bar) => bar.classList.contains('bg-primary'))).toHaveLength(2);
  });
});
