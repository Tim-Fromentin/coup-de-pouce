import { ApplicationRef } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { InstanceService } from './instance.service';

describe('InstanceService', () => {
  let service: InstanceService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(InstanceService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('charge le nom de l’instance depuis l’API', async () => {
    TestBed.tick();

    const request = http.expectOne('/api/instance');
    expect(request.request.method).toBe('GET');
    request.flush({ name: 'Association test' });
    await TestBed.inject(ApplicationRef).whenStable();

    expect(service.instance.value()).toEqual({ name: 'Association test' });
  });

  it('expose l’erreur si l’API ne répond pas', async () => {
    TestBed.tick();

    http.expectOne('/api/instance').error(new ProgressEvent('error'));
    await TestBed.inject(ApplicationRef).whenStable();

    expect(service.instance.error()).toBeTruthy();
    expect(service.instance.hasValue()).toBe(false);
  });
});
