import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { SlotStep } from './slot-step';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ReservationDraftService } from '../reservation-draft.service';
import { errorInterceptor, UNREACHABLE_MESSAGE } from '../../../core/error.interceptor';

const SLOTS_URL = '/api/levels/1/subjects/2/slots';

describe('SlotStep', () => {
  let component: SlotStep;
  let fixture: ComponentFixture<SlotStep>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SlotStep],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(SlotStep);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

describe('loadSlots', () => {
  let fixture: ComponentFixture<SlotStep>;
  let http: HttpTestingController;
  let elView: HTMLElement;

  beforeEach(async () => {
    sessionStorage.clear();
    await TestBed.configureTestingModule({
      imports: [SlotStep],
      providers: [
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    }).compileComponents();

    const reservation = TestBed.inject(ReservationDraftService);
    http = TestBed.inject(HttpTestingController);
    reservation.selectLevel({ id: '1', name: 'primary' });
    reservation.selectSubject({ id: '2', name: 'math' });
    fixture = TestBed.createComponent(SlotStep);
    elView = fixture.nativeElement;
    fixture.detectChanges();
  });

  afterEach(() => {
    http.verify();
  });

  it('ignore une réponse qui ne correspond plus au mois affiché', async () => {
    const now = new Date();
    const nextMonth = new Date(Date.UTC(now.getFullYear(), now.getMonth() + 1, 1));
    const calendarDate = elView.querySelector('calendar-date');

    calendarDate?.dispatchEvent(new CustomEvent('focusday', { detail: nextMonth }));

    const [currentMonthRequest, nextMonthRequest] = http.match((request) =>
      request.url.startsWith('/api/levels/1/subjects/2/slots'),
    );
    nextMonthRequest.flush([]);
    currentMonthRequest.flush([
      {
        location: {
          id: 'l1',
          name: 'Local',
          address: '1 rue A',
          postalCode: '75001',
          city: 'Paris',
        },
        startAt: new Date(now.getFullYear(), now.getMonth(), 15, 14).toISOString(),
        endAt: new Date(now.getFullYear(), now.getMonth(), 15, 15).toISOString(),
      },
    ]);
    await fixture.whenStable();

    expect(elView.textContent).toContain('Plus de créneau ce mois-ci.');
  });

  it('ignore une erreur qui ne correspond plus au mois affiché', async () => {
    const now = new Date();
    const nextMonth = new Date(Date.UTC(now.getFullYear(), now.getMonth() + 1, 1));
    const calendarDate = elView.querySelector('calendar-date');

    calendarDate?.dispatchEvent(new CustomEvent('focusday', { detail: nextMonth }));

    const [currentMonthRequest, nextMonthRequest] = http.match((request) =>
      request.url.startsWith('/api/levels/1/subjects/2/slots'),
    );
    nextMonthRequest.flush([]);
    currentMonthRequest.flush(null, { status: 500, statusText: 'Server Error' });
    await fixture.whenStable();

    expect(elView.textContent).toContain('Plus de créneau ce mois-ci.');
  });

  it('affiche le mois et l’année sur une ligne, et suit le mois choisi', async () => {
    const heading = () => elView.querySelector('[slot="heading"]')?.textContent.trim();
    const calendarDate = elView.querySelector('calendar-date');

    calendarDate?.dispatchEvent(
      new CustomEvent('focusday', { detail: new Date(Date.UTC(2027, 1, 1)) }),
    );
    await fixture.whenStable();
    expect(heading()).toBe('Février 2027');

    calendarDate?.dispatchEvent(
      new CustomEvent('focusday', { detail: new Date(Date.UTC(2027, 7, 1)) }),
    );
    await fixture.whenStable();
    expect(heading()).toBe('Août 2027');

    http.match((request) => request.url.startsWith(SLOTS_URL));
  });

  it('affiche « Réessayer » quand le back est injoignable', async () => {
    http
      .expectOne((request) => request.url.startsWith(SLOTS_URL))
      .error(new ProgressEvent('error'), { status: 0, statusText: 'Unknown Error' });
    await fixture.whenStable();

    const alert = elView.querySelector('[role="alert"]');
    expect(alert?.textContent).toContain(UNREACHABLE_MESSAGE);
    expect(alert?.querySelector('button')?.textContent.trim()).toBe('Réessayer');
  });

  it('relance le chargement des créneaux au clic sur « Réessayer »', async () => {
    http
      .expectOne((request) => request.url.startsWith(SLOTS_URL))
      .error(new ProgressEvent('error'), { status: 0, statusText: 'Unknown Error' });
    await fixture.whenStable();

    elView.querySelector<HTMLButtonElement>('[role="alert"] button')?.click();
    http.expectOne((request) => request.url.startsWith(SLOTS_URL)).flush([]);
    await fixture.whenStable();

    expect(elView.textContent).toContain('Plus de créneau ce mois-ci.');
    expect(elView.querySelector('[role="alert"]')).toBeNull();
  });
});
