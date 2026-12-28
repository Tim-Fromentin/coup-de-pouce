import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { SubjectStep } from './subject-step';
import { ReservationDraftService } from '../reservation-draft.service';
import {
  errorInterceptor,
  UNEXPECTED_MESSAGE,
  UNREACHABLE_MESSAGE,
} from '../../../core/error.interceptor';

const SUBJECTS_URL = '/api/levels/level-1/subjects';

describe('SubjectStep', () => {
  let component: SubjectStep;
  let fixture: ComponentFixture<SubjectStep>;
  let httpMock: HttpTestingController;
  const subjects = [
    { id: '1', name: 'Mathématiques' },
    { id: '2', name: 'Français' },
  ];

  async function createComponent(): Promise<void> {
    fixture = TestBed.createComponent(SubjectStep);
    component = fixture.componentInstance;
    await fixture.whenStable();
  }

  function findButton(label: string): HTMLButtonElement {
    const page: HTMLElement = fixture.nativeElement;
    return [...page.querySelectorAll('button')].find(
      (button) => button.textContent.trim() === label,
    )!;
  }

  beforeEach(async () => {
    sessionStorage.clear();
    await TestBed.configureTestingModule({
      imports: [SubjectStep],
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
      ],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
    TestBed.inject(ReservationDraftService).selectLevel({ id: 'level-1', name: 'CP' });
  });

  afterEach(() => httpMock.verify());

  it('charge les matières de la classe choisie', async () => {
    await createComponent();

    httpMock.expectOne(SUBJECTS_URL).flush(subjects);
    await fixture.whenStable();

    expect(findButton('Mathématiques')).toBeTruthy();
    expect(findButton('Français')).toBeTruthy();
  });

  it('enregistre la matière cliquée et la marque comme sélectionnée', async () => {
    await createComponent();
    httpMock.expectOne(SUBJECTS_URL).flush(subjects);
    await fixture.whenStable();

    const mathButton = findButton('Mathématiques');
    const frenchButton = findButton('Français');
    mathButton.click();
    await fixture.whenStable();

    const reservation = TestBed.inject(ReservationDraftService);
    expect(reservation.subject()).toEqual({ id: '1', name: 'Mathématiques' });
    expect(mathButton.getAttribute('aria-pressed')).toBe('true');
    expect(frenchButton.getAttribute('aria-pressed')).toBe('false');
  });

  it('affiche un message quand aucune matière n’est proposée pour la classe', async () => {
    await createComponent();

    httpMock.expectOne(SUBJECTS_URL).flush([]);
    await fixture.whenStable();

    const page: HTMLElement = fixture.nativeElement;
    expect(page.textContent).toContain("Aucun bénévole pour cette classe pour l'instant.");
    expect(page.querySelector('[aria-pressed]')).toBeNull();
  });

  it('affiche le message d’erreur quand les matières ne peuvent pas être chargées', async () => {
    await createComponent();

    httpMock.expectOne(SUBJECTS_URL).flush(null, { status: 500, statusText: 'Error' });
    await fixture.whenStable();

    const page: HTMLElement = fixture.nativeElement;
    expect(page.querySelector('[role="alert"]')?.textContent).toContain(UNEXPECTED_MESSAGE);
    expect(page.querySelector('app-loading-indicator')).toBeNull();
    expect(page.querySelector('[aria-pressed]')).toBeNull();
  });

  it('affiche « Réessayer » quand le back est injoignable', async () => {
    await createComponent();

    httpMock
      .expectOne(SUBJECTS_URL)
      .error(new ProgressEvent('error'), { status: 0, statusText: 'Unknown Error' });
    await fixture.whenStable();

    const page: HTMLElement = fixture.nativeElement;
    const alert = page.querySelector('[role="alert"]');
    expect(alert?.textContent).toContain(UNREACHABLE_MESSAGE);
    expect(alert?.querySelector('button')?.textContent.trim()).toBe('Réessayer');
  });

  it('relance le chargement des matières au clic sur « Réessayer »', async () => {
    await createComponent();
    httpMock
      .expectOne(SUBJECTS_URL)
      .error(new ProgressEvent('error'), { status: 0, statusText: 'Unknown Error' });
    await fixture.whenStable();

    const page: HTMLElement = fixture.nativeElement;
    page.querySelector<HTMLButtonElement>('[role="alert"] button')?.click();
    httpMock.expectOne(SUBJECTS_URL).flush(subjects);
    await fixture.whenStable();

    expect(findButton('Mathématiques')).toBeTruthy();
    expect(findButton('Français')).toBeTruthy();
    expect(page.querySelector('[role="alert"]')).toBeNull();
  });

  it('affiche un message et reste sur la page quand on clique sur Voir les créneaux sans choisir de matière', async () => {
    await createComponent();
    httpMock.expectOne(SUBJECTS_URL).flush(subjects);
    await fixture.whenStable();

    const navigateByUrl = vi.spyOn(TestBed.inject(Router), 'navigateByUrl');
    const page: HTMLElement = fixture.nativeElement;
    expect(page.querySelector('[role="alert"]')).toBeNull();

    findButton('Voir les créneaux').click();
    await fixture.whenStable();

    const alert = page.querySelector('[role="alert"]');
    expect(alert?.textContent).toContain('Choisissez une matière pour continuer.');
    expect(navigateByUrl).not.toHaveBeenCalled();
  });

  it('mène à l’étape créneau quand on clique sur Voir les créneaux après avoir choisi une matière', async () => {
    await createComponent();
    httpMock.expectOne(SUBJECTS_URL).flush(subjects);
    await fixture.whenStable();

    const navigateByUrl = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    findButton('Mathématiques').click();
    findButton('Voir les créneaux').click();
    await fixture.whenStable();

    const page: HTMLElement = fixture.nativeElement;
    expect(navigateByUrl).toHaveBeenCalledWith('/reserver/creneau');
    expect(page.querySelector('[role="alert"]')).toBeNull();
  });

  it('n’appelle pas l’API quand aucune classe n’est choisie', async () => {
    TestBed.inject(ReservationDraftService).clear();

    await createComponent();

    httpMock.expectNone(() => true);
    expect(component).toBeTruthy();
  });
});
