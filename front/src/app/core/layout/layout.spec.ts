import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { Component } from '@angular/core';
import { Layout } from './layout';

@Component({ template: '' })
class EmptyScreen {}

describe('Layout', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Layout],
      providers: [
        provideRouter([
          { path: '', component: EmptyScreen },
          { path: 'reserver/niveau', component: EmptyScreen },
          { path: 'reserver/matiere', component: EmptyScreen },
          { path: 'reserver/recapitulatif', component: EmptyScreen },
          { path: 'reservation/confirmer', component: EmptyScreen },
          { path: 'reservation/annuler', component: EmptyScreen },
        ]),
      ],
    }).compileComponents();
  });

  async function renderAt(url: string): Promise<HTMLElement> {
    const fixture = TestBed.createComponent(Layout);
    await TestBed.inject(Router).navigateByUrl(url);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it("cache le bouton retour sur l'accueil et les liens reçus par email", async () => {
    const home = await renderAt('/');
    const confirmEmail = await renderAt('/reservation/confirmer?token=abcd');
    const cancelEmail = await renderAt('/reservation/annuler?token=abcd');

    expect(home.querySelector('button[aria-label="Retour"]')).toBeNull();
    expect(confirmEmail.querySelector('button[aria-label="Retour"]')).toBeNull();
    expect(cancelEmail.querySelector('button[aria-label="Retour"]')).toBeNull();
  });

  it('affiche le bouton retour sur une étape du parcours', async () => {
    const page = await renderAt('/reserver/niveau');

    expect(page.querySelector('button[aria-label="Retour"]')).not.toBeNull();
  });

  it('nomme les étapes dans l’en-tête et indique l’étape en cours', async () => {
    const page = await renderAt('/reserver/matiere');

    const current = page.querySelector(
      'ol[aria-label="Étapes de la réservation"] [aria-current="step"]',
    );
    expect(current?.textContent).toContain('Matière');
  });

  it('n’affiche pas les étapes en dehors du parcours', async () => {
    const page = await renderAt('/');

    expect(page.querySelector('ol[aria-label="Étapes de la réservation"]')).toBeNull();
  });

  it('affiche l’encart « Votre réservation » pendant le choix, pas sur l’accueil ni le récapitulatif', async () => {
    const step = await renderAt('/reserver/niveau');
    expect(step.querySelector('app-reservation-aside')).not.toBeNull();

    const home = await renderAt('/');
    expect(home.querySelector('app-reservation-aside')).toBeNull();

    const summary = await renderAt('/reserver/recapitulatif');
    expect(summary.querySelector('app-reservation-aside')).toBeNull();
  });
});
