import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { LegalNotice } from './legal-notice';

describe('LegalNotice', () => {
  it('nomme l’éditeur et l’hébergeur, et renvoie vers la page des données personnelles', async () => {
    await TestBed.configureTestingModule({
      imports: [LegalNotice],
      providers: [provideRouter([])],
    }).compileComponents();
    const fixture = TestBed.createComponent(LegalNotice);
    await fixture.whenStable();

    const page = fixture.nativeElement as HTMLElement;
    const headings = Array.from(page.querySelectorAll('h2')).map((h2) => h2.textContent?.trim());

    expect(headings).toContain('Éditeur du site');
    expect(headings).toContain('Hébergeur');
    expect(page.querySelector('a[href="/donnees-personnelles"]')).not.toBeNull();
  });
});
