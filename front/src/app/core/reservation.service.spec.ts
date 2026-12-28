import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ReservationService } from './reservation.service';

describe('ReservationService', () => {
  let service: ReservationService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ReservationService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('cancelSummaryUrl construit l’URL avec le jeton encodé', () => {
    expect(service.cancelSummaryUrl('a/b?c')).toBe('/api/reservations/cancel/a%2Fb%3Fc');
  });

  it('cancelReservation envoie un POST avec le jeton dans le corps', () => {
    service.cancelReservation('tokenabc').subscribe();

    const request = http.expectOne('/api/reservations/cancel');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ token: 'tokenabc' });
    request.flush(null);
  });
});
