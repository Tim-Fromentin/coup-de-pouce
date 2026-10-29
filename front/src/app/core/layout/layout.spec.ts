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

  it('cache le bouton retour sur l’accueil', async () => {
    const page = await renderAt('/');

    expect(page.querySelector('button[aria-label="Retour"]')).toBeNull();
  });

  it('affiche le bouton retour sur une étape du parcours', async () => {
    const page = await renderAt('/reserver/niveau');

    expect(page.querySelector('button[aria-label="Retour"]')).not.toBeNull();
  });
});
