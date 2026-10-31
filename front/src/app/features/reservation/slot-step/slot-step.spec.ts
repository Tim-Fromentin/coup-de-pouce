import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { SlotStep } from './slot-step';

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
