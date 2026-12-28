import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { LevelStep } from './level-step';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ReservationDraftService } from '../reservation-draft.service';
import {
  errorInterceptor,
  UNEXPECTED_MESSAGE,
  UNREACHABLE_MESSAGE,
} from '../../../core/error.interceptor';

describe('LevelStep', () => {
  let component: LevelStep;
  let fixture: ComponentFixture<LevelStep>;
  let httpMock: HttpTestingController;
  const levels = [
    { id: '1', name: 'CP', cycle: 'PRIMAIRE' },
    { id: '2', name: '6e', cycle: 'COLLEGE' },
  ];

  beforeEach(async () => {
    sessionStorage.clear();
    await TestBed.configureTestingModule({
      imports: [LevelStep],
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
      ],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(LevelStep);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  afterEach(() => httpMock.verify());

  it('enregistre la classe cliquée et la marque comme sélectionnée', async () => {
    httpMock.expectOne('/api/levels').flush(levels);
    await fixture.whenStable();

    const page: HTMLElement = fixture.nativeElement;
    const buttons = [...page.querySelectorAll('button')];
    const cpButton = buttons.find((button) => button.textContent.trim() === 'CP')!;
    const sixthButton = buttons.find((button) => button.textContent.trim() === '6e')!;

    cpButton.click();
    await fixture.whenStable();

    const reservation = TestBed.inject(ReservationDraftService);
    expect(reservation.level()).toEqual({ id: '1', name: 'CP' });
    expect(cpButton.getAttribute('aria-pressed')).toBe('true');
    expect(sixthButton.getAttribute('aria-pressed')).toBe('false');
  });

  it('regroupe les classes par cycle et masque les cycles vides', async () => {
    httpMock.expectOne('/api/levels').flush(levels);
    await fixture.whenStable();

    const page: HTMLElement = fixture.nativeElement;
    const titles = [...page.querySelectorAll('h2')].map((title) => title.textContent.trim());
    expect(titles).toEqual(['Primaire', 'Collège']);
  });

  it('affiche un message et reste sur la page quand on clique sur Continuer sans choisir de classe', async () => {
    httpMock.expectOne('/api/levels').flush(levels);
    await fixture.whenStable();

    const navigateByUrl = vi.spyOn(TestBed.inject(Router), 'navigateByUrl');

    const page: HTMLElement = fixture.nativeElement;
    const continueButton = [...page.querySelectorAll('button')].find(
      (button) => button.textContent.trim() === 'Continuer',
    )!;
    expect(page.querySelector('[role="alert"]')).toBeNull();

    continueButton.click();
    await fixture.whenStable();

    const alert = page.querySelector('[role="alert"]');
    expect(alert?.textContent).toContain('Choisissez une classe pour continuer.');
    expect(navigateByUrl).not.toHaveBeenCalled();
  });

  it('affiche le message d’erreur quand les classes ne peuvent pas être chargées', async () => {
    httpMock.expectOne('/api/levels').flush(null, { status: 500, statusText: 'Error' });
    await fixture.whenStable();

    const page: HTMLElement = fixture.nativeElement;
    expect(page.querySelector('[role="alert"]')?.textContent).toContain(UNEXPECTED_MESSAGE);
    expect(page.querySelector('app-loading-indicator')).toBeNull();
    expect(page.querySelector('h2')).toBeNull();
  });

  it('affiche « Réessayer » quand le back est injoignable', async () => {
    httpMock
      .expectOne('/api/levels')
      .error(new ProgressEvent('error'), { status: 0, statusText: 'Unknown Error' });
    await fixture.whenStable();

    const page: HTMLElement = fixture.nativeElement;
    const alert = page.querySelector('[role="alert"]');
    expect(alert?.textContent).toContain(UNREACHABLE_MESSAGE);
    expect(alert?.querySelector('button')?.textContent.trim()).toBe('Réessayer');
  });

  it('relance le chargement des classes au clic sur « Réessayer »', async () => {
    httpMock
      .expectOne('/api/levels')
      .error(new ProgressEvent('error'), { status: 0, statusText: 'Unknown Error' });
    await fixture.whenStable();

    const page: HTMLElement = fixture.nativeElement;
    page.querySelector<HTMLButtonElement>('[role="alert"] button')?.click();
    httpMock.expectOne('/api/levels').flush(levels);
    await fixture.whenStable();

    const titles = [...page.querySelectorAll('h2')].map((title) => title.textContent.trim());
    expect(titles).toEqual(['Primaire', 'Collège']);
    expect(page.querySelector('[role="alert"]')).toBeNull();
  });

  it('mène à l’étape matière quand on clique sur Continuer après avoir choisi une classe', async () => {
    httpMock.expectOne('/api/levels').flush(levels);
    await fixture.whenStable();

    const navigateByUrl = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    const page: HTMLElement = fixture.nativeElement;
    const buttons = [...page.querySelectorAll('button')];
    const cpButton = buttons.find((button) => button.textContent.trim() === 'CP')!;
    const continueButton = buttons.find((button) => button.textContent.trim() === 'Continuer')!;

    cpButton.click();
    continueButton.click();
    await fixture.whenStable();

    expect(navigateByUrl).toHaveBeenCalledWith('/reserver/matiere');
    expect(page.querySelector('[role="alert"]')).toBeNull();
  });

  it('crée le composant', () => {
    httpMock.expectOne('/api/levels');

    expect(component).toBeTruthy();
  });
});
