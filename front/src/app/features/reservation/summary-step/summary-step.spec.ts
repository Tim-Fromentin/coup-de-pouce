import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { SummaryStep } from './summary-step';
import { ReservationDraftService } from '../reservation-draft.service';
import {
  errorInterceptor,
  INVALID_REQUEST_MESSAGE,
  TOO_MANY_REQUESTS_MESSAGE,
  UNREACHABLE_MESSAGE,
} from '../../../core/error.interceptor';

const RESERVATIONS_URL = '/api/reservations';

describe('SummaryStep', () => {
  let fixture: ComponentFixture<SummaryStep>;
  let http: HttpTestingController;
  let elView: HTMLElement;
  let navigateSpy: ReturnType<typeof vi.spyOn>;

  async function createComponent(withDraft = true): Promise<void> {
    if (withDraft) {
      const draft = TestBed.inject(ReservationDraftService);
      draft.selectLevel({ id: 'level-1', name: '4e' });
      draft.selectSubject({ id: 'subject-1', name: 'Mathématiques' });
      draft.selectSlot({
        location: {
          id: 'location-1',
          name: 'Médiathèque',
          address: '1 rue de la Paix',
          postalCode: '75001',
          city: 'Paris',
        },
        startAt: '2026-12-02T14:00:00Z',
        endAt: '2026-12-02T15:00:00Z',
      });
      draft.saveStudentInfo(true, 'Léa', 'lea@example.com', true);
    }

    fixture = TestBed.createComponent(SummaryStep);
    elView = fixture.nativeElement;
    await fixture.whenStable();
  }

  function submitButton(): HTMLButtonElement {
    return elView.querySelector<HTMLButtonElement>('app-bottom-actions .btn-primary')!;
  }

  async function submitAndFail(status: number, body: object | null = null): Promise<void> {
    submitButton().click();
    const request = http.expectOne(RESERVATIONS_URL);
    if (status === 0) {
      request.error(new ProgressEvent('error'), { status: 0, statusText: 'Unknown Error' });
    } else {
      request.flush(body, { status, statusText: 'Error' });
    }
    await fixture.whenStable();
  }

  beforeEach(async () => {
    sessionStorage.clear();
    await TestBed.configureTestingModule({
      imports: [SummaryStep],
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
      ],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    navigateSpy = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
  });

  afterEach(() => {
    http.verify();
  });

  it('affiche un prénom contenant du HTML comme du texte', async () => {
    TestBed.inject(ReservationDraftService).saveStudentInfo(
      false,
      '<script>alert(1)</script><b>Inès</b>',
      'parent@example.org',
      true,
    );
    await createComponent(false);

    expect(elView.textContent).toContain('<script>alert(1)</script><b>Inès</b>');
    expect(elView.querySelector('script, dd b')).toBeNull();
  });

  it('envoie la réservation avec les informations du brouillon', async () => {
    await createComponent();

    submitButton().click();
    const request = http.expectOne(RESERVATIONS_URL);

    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      levelId: 'level-1',
      subjectId: 'subject-1',
      startAt: '2026-12-02T14:00:00Z',
      locationId: 'location-1',
      isAdult: true,
      firstName: 'Léa',
      email: 'lea@example.com',
      consent: true,
    });
    request.flush(null);
  });

  it('affiche « Envoi en cours… » et désactive le bouton pendant l’envoi', async () => {
    await createComponent();

    submitButton().click();
    await fixture.whenStable();

    expect(submitButton().disabled).toBe(true);
    expect(submitButton().textContent).toContain('Envoi en cours…');
    http.expectOne(RESERVATIONS_URL).flush(null);
  });

  it('mène à /reserver/verifiez-vos-emails quand la réservation est créée', async () => {
    await createComponent();

    submitButton().click();
    http.expectOne(RESERVATIONS_URL).flush(null);
    await fixture.whenStable();

    expect(navigateSpy).toHaveBeenCalledWith('/reserver/verifiez-vos-emails');
  });

  it('affiche le message de limite atteinte si le back répond 429', async () => {
    await createComponent();

    await submitAndFail(429, { status: 429, title: 'Too Many Requests' });

    expect(elView.querySelector('[role="alert"]')?.textContent).toContain(
      TOO_MANY_REQUESTS_MESSAGE,
    );
    expect(navigateSpy).not.toHaveBeenCalled();
  });

  it('affiche le message réseau si le back est injoignable', async () => {
    await createComponent();

    await submitAndFail(0);

    expect(elView.querySelector('[role="alert"]')?.textContent).toContain(UNREACHABLE_MESSAGE);
  });

  it('affiche « créneau déjà réservé » et le lien vers /reserver/creneau si le back répond 409', async () => {
    await createComponent();

    await submitAndFail(409, { status: 409, detail: 'Ce créneau est déjà réservé.' });

    expect(elView.querySelector('[role="alert"]')?.textContent).toContain(
      "Ce créneau vient d'être réservé par quelqu'un d'autre.",
    );
    const link = [...elView.querySelectorAll('a')].find((anchor) =>
      anchor.textContent.includes('Choisir un autre créneau'),
    );
    expect(link?.getAttribute('href')).toBe('/reserver/creneau');
  });

  it('affiche le message d’erreur si le back répond 400', async () => {
    await createComponent();

    await submitAndFail(400, { status: 400, title: 'Bad Request' });

    expect(elView.querySelector('[role="alert"]')?.textContent).toContain(INVALID_REQUEST_MESSAGE);
  });

  it('réactive le bouton après une erreur pour pouvoir réessayer', async () => {
    await createComponent();

    await submitAndFail(0);

    expect(submitButton().disabled).toBe(false);
    expect(submitButton().textContent).toContain('Réserver ce cours');
  });

  it('efface l’ancienne erreur lors d’un nouvel essai', async () => {
    await createComponent();
    await submitAndFail(0);

    submitButton().click();
    await fixture.whenStable();

    expect(elView.querySelector('[role="alert"]')).toBeNull();
    http.expectOne(RESERVATIONS_URL).flush(null);
  });

  it('n’envoie qu’un seul POST en cas de double clic', async () => {
    await createComponent();

    submitButton().click();
    submitButton().click();

    http.expectOne(RESERVATIONS_URL).flush(null);
  });

  it('n’envoie aucune requête si le brouillon est incomplet', async () => {
    await createComponent(false);

    submitButton().click();
    await fixture.whenStable();

    http.expectNone(RESERVATIONS_URL);
    expect(navigateSpy).not.toHaveBeenCalled();
  });
});
