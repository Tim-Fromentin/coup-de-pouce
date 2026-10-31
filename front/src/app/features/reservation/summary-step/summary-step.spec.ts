import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { SummaryStep } from './summary-step';

describe('SummaryStep', () => {
  let component: SummaryStep;
  let fixture: ComponentFixture<SummaryStep>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SummaryStep],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(SummaryStep);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
