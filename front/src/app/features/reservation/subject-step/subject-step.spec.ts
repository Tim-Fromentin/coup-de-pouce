import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { SubjectStep } from './subject-step';

describe('SubjectStep', () => {
  let component: SubjectStep;
  let fixture: ComponentFixture<SubjectStep>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubjectStep],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(SubjectStep);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
