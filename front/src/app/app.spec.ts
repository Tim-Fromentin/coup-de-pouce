import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([])],
    }).compileComponents();
  });

  it('affiche le layout avec le lien vers l’accueil', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();

    const homeLink = (fixture.nativeElement as HTMLElement).querySelector('header a[href="/"]');
    expect(homeLink?.textContent).toContain('Coup de pouce');
  });
});
