import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { App } from './app';
import { errorInterceptor } from './core/error.interceptor';

describe('App', () => {
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
      ],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('affiche le nom de l’instance dans le lien vers l’accueil', async () => {
    const fixture = TestBed.createComponent(App);
    TestBed.tick();

    http.expectOne('/api/instance').flush({ name: 'Association test' });
    await fixture.whenStable();

    const homeLink = (fixture.nativeElement as HTMLElement).querySelector('header a[href="/"]');
    expect(homeLink?.textContent).toContain('Association test');
  });
});
