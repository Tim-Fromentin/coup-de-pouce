import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Home } from './home';

describe('Home', () => {
  let page: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Home],
      providers: [provideRouter([])],
    }).compileComponents();

    const fixture = TestBed.createComponent(Home);
    await fixture.whenStable();
    page = fixture.nativeElement as HTMLElement;
  });

  it('mène au choix du niveau avec le bouton principal', () => {
    const button = page.querySelector('a[href="/reserver/niveau"]');

    expect(button?.textContent).toContain('Réserver un cours');
  });

  it('donne accès aux pages légales', () => {
    expect(page.querySelector('a[href="/mentions-legales"]')).not.toBeNull();
    expect(page.querySelector('a[href="/donnees-personnelles"]')).not.toBeNull();
  });
});
