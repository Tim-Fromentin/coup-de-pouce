import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { Confirmation } from './confirmation';
import { ReservationSummary } from '../../../core/reservation.service';
import { errorInterceptor, UNREACHABLE_MESSAGE } from '../../../core/error.interceptor';

describe('Confirmation', () => {
  let component: Confirmation;
  let fixture: ComponentFixture<Confirmation>;
  let http: HttpTestingController;
  let elView: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Confirmation],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);

    fixture = TestBed.createComponent(Confirmation);
    elView = fixture.nativeElement;
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it("n'envoie aucune requête et affiche « Lien non valable » sans jeton", () => {
    http.expectNone(
      (request) => request.url.startsWith('/api/reservations/confirm'),
      "Aucune requête de confirmation n'a été envoyée",
    );

    const errorTitle = elView.querySelector('h1');

    expect(errorTitle?.textContent).toContain('Lien non valable');
  });
});

describe('Confirmation with token', () => {
  let fixture: ComponentFixture<Confirmation>;
  let http: HttpTestingController;
  let elView: HTMLElement;
  let replaceStateSpy: ReturnType<typeof vi.spyOn>;

  const summary: ReservationSummary = {
    level: '4e',
    subject: 'Mathématiques',
    startAt: '2026-12-03T13:00:00Z',
    location: {
      id: 'location-1',
      name: 'Médiathèque',
      address: '12 rue de la Paix',
      postalCode: '75002',
      city: 'Paris',
    },
  };

  async function openSummary(): Promise<void> {
    const summaryRequest = http.expectOne(
      { method: 'POST', url: '/api/reservations/confirm' },
      'Récupère le récapitulatif de la réservation et la confirme.',
    );

    summaryRequest.flush(summary);
    await fixture.whenStable();
    expect(summaryRequest.request.body.token).toBe('tokenabc');
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Confirmation],
      providers: [
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { queryParamMap: convertToParamMap({ token: 'tokenabc' }) } },
        },
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
      ],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    replaceStateSpy = vi.spyOn(window.history, 'replaceState');

    fixture = TestBed.createComponent(Confirmation);
    elView = fixture.nativeElement;
    fixture.detectChanges();
  });

  afterEach(() => {
    http.verify();
    vi.restoreAllMocks();
  });

  it('affiche le chargement pendant la lecture du récapitulatif', () => {
    const summaryRequest = http.expectOne(
      { method: 'POST', url: '/api/reservations/confirm' },
      'Récupère le récapitulatif de la réservation et la confirme.',
    );

    expect(elView.textContent).toContain('Confirmation de votre réservation…');
    expect(summaryRequest.request.body.token).toBe('tokenabc');

    summaryRequest.flush(summary);
  });

  it('confirme la réservation et affiche le récapitulatif du cours', async () => {
    await openSummary();

    expect(elView.textContent).toContain('4e');
    expect(elView.textContent).toContain('Mathématiques');
    expect(elView.textContent).toContain('Médiathèque');
    expect(elView.textContent).toContain('12 rue de la Paix');
    expect(elView.textContent).toContain('Paris');
    expect(elView.textContent).toContain('75002');
    expect(elView.querySelector('h1')?.textContent).toContain('confirmé');
  });

  it('affiche « Lien non valable » sans « Réessayer » pour un 404', async () => {
    const backMessage = "Ce lien de confirmation n'est pas valide.";
    const summaryRequest = http.expectOne(
      { method: 'POST', url: '/api/reservations/confirm' },
      'Récupère le récapitulatif de la réservation et la confirme.',
    );

    summaryRequest.flush({ detail: backMessage }, { status: 404, statusText: 'Not Found' });

    await fixture.whenStable();

    const errorTitle = elView.querySelector('h1');

    expect(summaryRequest.request.body.token).toBe('tokenabc');
    expect(errorTitle?.textContent).toContain('Lien non valable');
    expect(elView.textContent).not.toContain('Réessayer');
  });

  it('affiche « Lien non valable » sans « Réessayer » pour un 400', async () => {
    http
      .expectOne({ method: 'POST', url: '/api/reservations/confirm' })
      .error(new ProgressEvent('error'), { status: 400, statusText: 'Unknown Error' });
    await fixture.whenStable();

    expect(elView.textContent).toContain('Lien non valable');
    expect(elView.textContent).not.toContain('Réessayer');
  });

  it("affiche l'écran « lien expiré » pour un 410", async () => {
    http
      .expectOne({ method: 'POST', url: '/api/reservations/confirm' })
      .error(new ProgressEvent('error'), { status: 410, statusText: 'Gone' });
    await fixture.whenStable();
    const title = elView.querySelector('h1');

    expect(title?.textContent).toContain('Lien expiré');
  });

  it("retire le jeton de l'URL à l'ouverture.", () => {
    expect(replaceStateSpy).toHaveBeenCalledWith(null, '', '/reservation/confirmer');

    http.expectOne({ method: 'POST', url: '/api/reservations/confirm' }).flush(summary);
  });

  it('affiche le message et « Réessayer » si le back est injoignable', async () => {
    http
      .expectOne({ method: 'POST', url: '/api/reservations/confirm' })
      .error(new ProgressEvent('error'), { status: 0, statusText: 'Unknown Error' });

    await fixture.whenStable();

    expect(elView.textContent).toContain('Réessayer');
    expect(elView.querySelector('h1')?.textContent).toContain(
      "Confirmation impossible pour l'instant",
    );
    expect(elView.querySelector('[role="alert"]')?.textContent).toContain(UNREACHABLE_MESSAGE);
  });

  it('relance la confirmation au clic sur « Réessayer »', async () => {
    http
      .expectOne({ method: 'POST', url: '/api/reservations/confirm' })
      .error(new ProgressEvent('error'), { status: 0, statusText: 'Unknown Error' });

    await fixture.whenStable();

    expect(elView.textContent).toContain('Réessayer');

    elView.querySelector<HTMLButtonElement>('[role="alert"] > button')?.click();
    const summaryRequest = http.expectOne(
      { method: 'POST', url: '/api/reservations/confirm' },
      'Récupère le récapitulatif de la réservation et la confirme.',
    );

    summaryRequest.flush(summary);
    await fixture.whenStable();
    expect(elView.querySelector('h1')?.textContent).toContain('confirmé');
  });
});
