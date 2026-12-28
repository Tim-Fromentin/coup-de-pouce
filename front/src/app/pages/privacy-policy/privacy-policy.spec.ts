import { TestBed } from '@angular/core/testing';
import { PrivacyPolicy } from './privacy-policy';

describe('PrivacyPolicy', () => {
  it('commence par un résumé et explique les points demandés par le RGPD', async () => {
    const fixture = TestBed.createComponent(PrivacyPolicy);
    await fixture.whenStable();

    const page = fixture.nativeElement as HTMLElement;
    const headings = Array.from(page.querySelectorAll('h2')).map((h2) => h2.textContent?.trim());

    expect(page.querySelector('h1 + p')?.textContent).toContain('En bref');
    expect(headings).toEqual([
      'Qui est responsable ?',
      'Quelles données ?',
      'Pourquoi ?',
      'Qui les voit ?',
      'Combien de temps ?',
      'Sur votre appareil',
      'Vos droits',
    ]);
  });
});
