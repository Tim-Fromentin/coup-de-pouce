import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { ReservationSummary } from '../../../core/reservation.service';
import { Cancellation } from './cancellation';
import { errorInterceptor, UNREACHABLE_MESSAGE } from '../../../core/error.interceptor';

describe('Cancellation', () => {
  let component: Cancellation;
  let fixture: ComponentFixture<Cancellation>;
  let http: HttpTestingController;
  let elView: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Cancellation],
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
      ],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);

    fixture = TestBed.createComponent(Cancellation);
    elView = fixture.nativeElement;
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  afterEach(() => {
    http.verify();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it("n'envoie aucune requête et affiche « Lien non valable » sans jeton", () => {
    http.expectNone(
      (request) => request.url.startsWith('/api/reservations/cancel'),
      "Aucune requête d'annulation n'a été envoyée",
    );

    const errorTitle = elView.querySelector('h1');

    expect(errorTitle?.textContent).toContain('Lien non valable');
  });
});

describe('Cancellation with token', () => {
  let fixture: ComponentFixture<Cancellation>;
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
    http
      .expectOne('/api/reservations/cancel/tokenabc', 'Récupère le récapitulatif de la réservation')
      .flush(summary);
    await fixture.whenStable();
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Cancellation],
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

    fixture = TestBed.createComponent(Cancellation);
    elView = fixture.nativeElement;
    fixture.detectChanges();
  });

  afterEach(() => {
    http.verify();
    vi.restoreAllMocks();
  });

  it('retire le jeton de la barre d’adresse', () => {
    expect(replaceStateSpy).toHaveBeenCalledWith(null, '', '/reservation/annuler');

    http.expectOne('/api/reservations/cancel/tokenabc').flush(summary);
  });

  it('affiche le chargement pendant la lecture du récapitulatif', () => {
    const summaryRequest = http.expectOne(
      '/api/reservations/cancel/tokenabc',
      'Récupère le récapitulatif de la réservation',
    );

    expect(elView.textContent).toContain('Chargement du cours…');

    summaryRequest.flush(summary);
  });

  it("affiche le récapitulatif sans rien annuler à l'ouverture", async () => {
    await openSummary();

    expect(elView.textContent).toContain('4e');
    expect(elView.textContent).toContain('Mathématiques');
    expect(elView.textContent).toContain('Médiathèque');
    expect(elView.textContent).toContain('12 rue de la Paix');
    expect(elView.textContent).toContain('Paris');
    expect(elView.textContent).toContain('75002');

    http.expectNone(
      (request) => request.method === 'POST',
      "Ne lance pas directement l'annulation",
    );
  });

  it('affiche « Lien non valable » si le back répond 404', async () => {
    const backMessage = "Ce lien d'annulation n'est pas valide.";
    const summaryRequest = http.expectOne(
      '/api/reservations/cancel/tokenabc',
      'Récupère le récapitulatif de la réservation',
    );

    summaryRequest.flush({ detail: backMessage }, { status: 404, statusText: 'Not Found' });

    await fixture.whenStable();

    const errorTitle = elView.querySelector('h1');

    expect(errorTitle?.textContent).toContain('Lien non valable');
    expect(elView.textContent).not.toContain(backMessage);
    expect(elView.textContent).not.toContain('Réessayer');
  });

  it('affiche le message et « Réessayer » si le back est injoignable', async () => {
    http
      .expectOne('/api/reservations/cancel/tokenabc')
      .error(new ProgressEvent('error'), { status: 0, statusText: 'Unknown Error' });
    await fixture.whenStable();

    expect(elView.querySelector('h1')?.textContent).toContain("Impossible d'afficher ce cours");
    expect(elView.querySelector('[role="alert"]')?.textContent).toContain(UNREACHABLE_MESSAGE);
    expect(elView.textContent).not.toContain('Lien non valable');
  });

  it('relance le récapitulatif au clic sur « Réessayer » et l’affiche', async () => {
    http
      .expectOne('/api/reservations/cancel/tokenabc')
      .error(new ProgressEvent('error'), { status: 0, statusText: 'Unknown Error' });
    await fixture.whenStable();

    elView.querySelector<HTMLButtonElement>('[role="alert"] button')?.click();
    // reload() relance l'appel au prochain cycle de rendu
    fixture.detectChanges();
    await openSummary();

    expect(elView.textContent).toContain('Annuler ce cours ?');
    expect(elView.querySelector('[role="alert"]')).toBeNull();
  });

  it('annule le cours et affiche « Le cours est annulé »', async () => {
    await openSummary();

    const button = elView.querySelector('button');
    button?.click();

    const cancelRequest = http.expectOne('/api/reservations/cancel', 'Annulation du cours');

    expect(cancelRequest.request.method).toBe('POST');
    expect(cancelRequest.request.body).toEqual({ token: 'tokenabc' });

    cancelRequest.flush(null);

    await fixture.whenStable();

    expect(elView.textContent).toContain('Le cours est annulé');
  });

  it("affiche le message du back si l'annulation échoue", async () => {
    const backMessage = "Ce lien d'annulation n'est pas valide.";
    await openSummary();

    elView.querySelector('button')?.click();
    http
      .expectOne('/api/reservations/cancel', 'Annulation du cours')
      .flush({ detail: backMessage }, { status: 404, statusText: 'Not Found' });
    await fixture.whenStable();

    expect(elView.querySelector('[role="alert"]')?.textContent).toContain(backMessage);
    expect(elView.textContent).toContain('Annuler ce cours ?');
    expect(elView.textContent).not.toContain('Le cours est annulé');
  });

  it('n’envoie qu’un seul POST en cas de double clic', async () => {
    await openSummary();

    const button = elView.querySelector('button');
    button?.click();
    button?.click();

    http.expectOne('/api/reservations/cancel', 'Un seul POST d’annulation').flush(null);
    await fixture.whenStable();

    expect(elView.textContent).toContain('Le cours est annulé');
  });

  it('efface l’ancienne erreur lors d’un nouvel essai', async () => {
    const backMessage = 'Le service est indisponible.';
    await openSummary();

    elView.querySelector('button')?.click();
    http
      .expectOne('/api/reservations/cancel')
      .flush({ detail: backMessage }, { status: 404, statusText: 'Not Found' });
    await fixture.whenStable();
    expect(elView.textContent).toContain(backMessage);

    elView.querySelector('button')?.click();
    fixture.detectChanges();
    expect(elView.querySelector('[role="alert"]')).toBeNull();

    http.expectOne('/api/reservations/cancel').flush(null);
    await fixture.whenStable();
  });
});

describe('Cancellation with a token to encode', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Cancellation],
      providers: [
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { queryParamMap: convertToParamMap({ token: 'a/b?c' }) } },
        },
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
      ],
    }).compileComponents();
  });

  it('encode le jeton dans l’URL du récapitulatif', () => {
    const http = TestBed.inject(HttpTestingController);
    TestBed.createComponent(Cancellation).detectChanges();

    http.expectOne('/api/reservations/cancel/a%2Fb%3Fc').flush(null);
    http.verify();
  });
});
