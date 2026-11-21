import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Cancellation } from './cancellation';

describe('Cancellation', () => {
  let component: Cancellation;
  let fixture: ComponentFixture<Cancellation>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Cancellation],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(Cancellation);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
