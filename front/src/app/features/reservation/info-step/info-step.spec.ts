import { ComponentFixture, TestBed } from '@angular/core/testing';
import { InfoStep } from './info-step';

describe('InfoStep', () => {
  let component: InfoStep;
  let fixture: ComponentFixture<InfoStep>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [InfoStep],
    }).compileComponents();

    fixture = TestBed.createComponent(InfoStep);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
