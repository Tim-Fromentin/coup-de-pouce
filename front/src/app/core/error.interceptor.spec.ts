import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import {
  errorInterceptor,
  INVALID_REQUEST_MESSAGE,
  TOO_MANY_REQUESTS_MESSAGE,
  UNEXPECTED_MESSAGE,
  UNREACHABLE_MESSAGE,
} from './error.interceptor';
import { ApiError } from './api-error';

describe('errorInterceptor', () => {
  const url = '/api/test';
  let http: HttpClient;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  function requestError(): () => ApiError | undefined {
    let received: ApiError | undefined;
    http.get(url).subscribe({ error: (error: ApiError) => (received = error) });
    return () => received;
  }

  function respondWith(status: number, body: object | null = null): void {
    httpMock.expectOne(url).flush(body, { status, statusText: 'Error' });
  }

  it('renvoie un message clair quand le back est injoignable', () => {
    const received = requestError();

    httpMock.expectOne(url).error(new ProgressEvent('error'));

    expect(received()).toBeInstanceOf(ApiError);
    expect(received()?.status).toBe(0);
    expect(received()?.message).toBe(UNREACHABLE_MESSAGE);
  });

  it.each([404, 409, 410])('reprend le detail du back pour le statut %i', (status) => {
    const received = requestError();

    respondWith(status, { status, title: 'Erreur', detail: 'Ce créneau n’est plus disponible.' });

    expect(received()?.status).toBe(status);
    expect(received()?.message).toBe('Ce créneau n’est plus disponible.');
  });

  it('renvoie le message générique quand un 404 n’a pas de detail', () => {
    const received = requestError();

    respondWith(404, { status: 404, title: 'Not Found' });

    expect(received()?.message).toBe(UNEXPECTED_MESSAGE);
  });

  it('renvoie le message de limite atteinte pour un 429', () => {
    const received = requestError();

    respondWith(429, { status: 429, title: 'Too Many Requests' });

    expect(received()?.message).toBe(TOO_MANY_REQUESTS_MESSAGE);
  });

  it('renvoie le message de formulaire invalide pour un 400', () => {
    const received = requestError();

    respondWith(400, { status: 400, detail: 'Invalid request content.' });

    expect(received()?.status).toBe(400);
    expect(received()?.message).toBe(INVALID_REQUEST_MESSAGE);
  });

  it('ne montre jamais le detail technique d’une erreur 500', () => {
    const received = requestError();

    respondWith(500, { status: 500, detail: 'NullPointerException in ReservationService' });

    expect(received()?.status).toBe(500);
    expect(received()?.message).toBe(UNEXPECTED_MESSAGE);
  });
});
