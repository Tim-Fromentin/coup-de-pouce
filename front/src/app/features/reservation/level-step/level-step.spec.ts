import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { LevelStep } from './level-step';

describe('LevelStep', () => {
  let component: LevelStep;
  let fixture: ComponentFixture<LevelStep>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LevelStep],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(LevelStep);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
