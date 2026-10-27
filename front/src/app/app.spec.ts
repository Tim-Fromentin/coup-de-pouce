import { TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { App } from './app';
import { errorInterceptor, UNREACHABLE_MESSAGE } from './core/error.interceptor';

describe('App', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
      ],
    }).compileComponents();
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('affiche les niveaux renvoyés par l’API', async () => {
    const fixture = TestBed.createComponent(App);

    httpMock.expectOne('/api/levels').flush([
      { id: '1', name: 'CP' },
      { id: '2', name: 'CE1' },
    ]);
    await fixture.whenStable();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Coup de pouce');
    expect(text).toContain('CP');
    expect(text).toContain('CE1');
    expect(text).not.toContain(UNREACHABLE_MESSAGE);
  });

  it('affiche un message clair quand le back est injoignable', async () => {
    const fixture = TestBed.createComponent(App);

    httpMock.expectOne('/api/levels').error(new ProgressEvent('error'));
    await fixture.whenStable();

    const alert = (fixture.nativeElement as HTMLElement).querySelector('[role="alert"]');
    expect(alert?.textContent).toContain(UNREACHABLE_MESSAGE);
  });
});
